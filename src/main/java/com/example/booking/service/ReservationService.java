package com.example.booking.service;

import com.example.booking.api.dto.PageResponse;
import com.example.booking.api.dto.ReservationResponse;
import com.example.booking.api.exception.ApiException;
import com.example.booking.domain.Reservation;
import com.example.booking.repository.ReservationMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Fachada pública de reservas. deliberadamente SIN transacción: delega en
 * {@link ReservationTxService} y traduce las colisiones de índices unique
 * (DuplicateKeyException => SQLState 23505) en respuestas de API.
 *
 * <p>Tras un fallo de constraint, la transacción del bean transaccional queda
 * abortada y rollback-only; por eso aquí las re-lecturas se hacen con
 * transacciones nuevas (autocommit), viendo sólo datos confirmados (committed).
 */
@Service
public class ReservationService {

    private static final int MAX_PAGE_SIZE = 100;

    private final ReservationTxService txService;
    private final ReservationMapper reservationMapper;

    public ReservationService(ReservationTxService txService, ReservationMapper reservationMapper) {
        this.txService = txService;
        this.reservationMapper = reservationMapper;
    }

    /** Resultado de un intento de creación: {@code replay=true} si la clave
     *  de idempotencia ya había sido usada con éxito (mismo usuario+evento). */
    public record CreateOutcome(Reservation reservation, boolean replay) {}

    public CreateOutcome create(long eventId, String userId, UUID idempotencyKey) {
        try {
            Reservation reservation = txService.create(eventId, userId, idempotencyKey);
            return new CreateOutcome(reservation, false);
        } catch (DuplicateKeyException e) {
            return resolveConflict(eventId, userId, idempotencyKey);
        }
    }

    /**
     * Traduce la colisión de unique index ocurrida dentro de la transacción:
     * <ul>
     *   <li>Clave ganadora de mismo usuario+evento => replay (200).</li>
     *   <li>Claveganadora de otro usuario/evento => 409 IDEMPOTENCY_KEY_MISMATCH.</li>
     *   <li>Colisión por el índice parcial (usuario ya reservado) => 409 USER_ALREADY_BOOKED.</li>
     * </ul>
     */
    private CreateOutcome resolveConflict(long eventId, String userId, UUID idempotencyKey) {
        Reservation winner = reservationMapper.selectByIdempotencyKey(idempotencyKey.toString());
        if (winner != null) {
            if (winner.getUserId().equals(userId) && winner.getEventId() == eventId) {
                return new CreateOutcome(winner, true);
            }
            throw ApiException.idempotencyKeyMismatch();
        }
        // La clave no existía: la colisión venía del índice parcial
        // (event_id, user_id) WHERE status='CONFIRMED'.
        Reservation active = reservationMapper.selectActiveByEventAndUser(eventId, userId);
        if (active != null) {
            throw ApiException.userAlreadyBooked(eventId, userId);
        }
        // No se puede explicar: propagar el error original (500).
        throw new RuntimeException("Unexpected conflict for key " + idempotencyKey);
    }

    public ReservationResponse cancel(long reservationId, String userId) {
        return ReservationResponse.from(txService.cancel(reservationId, userId));
    }

    public PageResponse<ReservationResponse> listMine(String userId, String status, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        String safeStatus = (status == null || status.isBlank()) ? null : status.trim().toUpperCase();
        var content = reservationMapper.selectByUser(userId, safeStatus, safePage * safeSize, safeSize);
        long total = reservationMapper.countByUser(userId, safeStatus);
        return PageResponse.of(content.stream().map(ReservationResponse::from).toList(),
                safePage, safeSize, total);
    }
}
