package com.example.booking.service;

import com.example.booking.api.exception.ApiException;
import com.example.booking.domain.Event;
import com.example.booking.domain.Reservation;
import com.example.booking.domain.ReservationStatus;
import com.example.booking.repository.EventMapper;
import com.example.booking.repository.ReservationMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Operaciones de escritura sobre reservas, siempre dentro de una transacción.
 *
 * <p>Garantías de concurrencia (READ COMMITTED basta):
 * <ul>
 *   <li>No sobreventa: el UPDATE de capacidad lleva guarda
 *       {@code reserved_count < capacity}; PostgreSQL serializa los updates
 *       sobre la misma fila del evento y re-evalúa el WHERE (EvalPlanQual).</li>
 *   <li>Idempotencia: índice unique sobre {@code idempotency_key}; el segundo
 *       INSERT concurrente con la misma clave bloquea y luego falla con 23505.</li>
 *   <li>Máx. 1 activa por usuario/evento: índice unique parcial.</li>
 * </ul>
 *
 * <p>Esta clase NO captura {@link DuplicateKeyException: el orquestador
 * {@link ReservationService} lo hace fuera de transacción, porque al fallar
 * un INSERT la transacción de PostgreSQL queda abortada y no admite más SQL.
 */
@Service
public class ReservationTxService {

    private final EventMapper eventMapper;
    private final ReservationMapper reservationMapper;

    public ReservationTxService(EventMapper eventMapper, ReservationMapper reservationMapper) {
        this.eventMapper = eventMapper;
        this.reservationMapper = reservationMapper;
    }

    /**
     * Crea una reserva CONFIRMED con control de aforo e idempotencia.
     *
     * @throws ApiException EVENT_NOT_FOUND, EVENT_FULL, USER_ALREADY_BOOKED
     * @throws DuplicateKeyException si la clave de idempotencia (o la regla de
     *         1 activa por usuario/evento) choca con una reserva ya confirmada.
     */
    @Transactional
    public Reservation create(long eventId, String userId, UUID idempotencyKey) {
        // Viaje rápido: el usuario ya tiene reserva activa para este evento.
        // (La condición de carrera la cierra el índice unique parcial en la BD.)
        if (reservationMapper.selectActiveByEventAndUser(eventId, userId) != null) {
            throw ApiException.userAlreadyBooked(eventId, userId);
        }

        Event event = eventMapper.selectById(eventId);
        if (event == null) {
            throw ApiException.eventNotFound(eventId);
        }

        // Guarda atómica de aforo: sólo incrementa si hay plazas.
        if (eventMapper.incrementReservedCount(eventId) == 0) {
            throw ApiException.eventFull(eventId);
        }

        Reservation reservation = new Reservation();
        reservation.setEventId(eventId);
        reservation.setUserId(userId);
        reservation.setIdempotencyKey(idempotencyKey.toString()); // Guardar UUID como texto.
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservationMapper.insert(reservation);
        return reservation;
    }

    /**
     * Cancela una reserva CONFIRMED del usuario y libera plaza.
     * Idempotente: cancelar dos veces no decrementa dos veces el contador.
     */
    @Transactional
    public Reservation cancel(long reservationId, String userId) {
        int transitioned = reservationMapper.cancelConfirmed(reservationId, userId);
        Reservation reservation = reservationMapper.selectById(reservationId);

        if (reservation == null || !reservation.getUserId().equals(userId)) {
            throw ApiException.reservationNotFound(reservationId);
        }
        if (transitioned == 0) {
            // Ya estaba CANCELLED (esta llamada o una concurrente): no-op.
            return reservation;
        }
        eventMapper.decrementReservedCount(reservation.getEventId());
        return reservation;
    }
}
