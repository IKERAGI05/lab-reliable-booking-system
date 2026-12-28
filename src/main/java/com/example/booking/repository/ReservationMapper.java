package com.example.booking.repository;

import com.example.booking.domain.Reservation;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ReservationMapper {

    /** INSERT con {@code useGeneratedKeys}; puede lanzar DuplicateKeyException. */
    int insert(Reservation reservation);

    Reservation selectById(@Param("id") long id);

    Reservation selectByIdempotencyKey(@Param("idempotencyKey") String idempotencyKey);

    /** Reserva activa (CONFIRMED) del usuario para el evento, si existe. */
    Reservation selectActiveByEventAndUser(@Param("eventId") long eventId, @Param("userId") String userId);

    List<Reservation> selectByUser(@Param("userId") String userId,
                                   @Param("status") String status,
                                   @Param("offset") int offset,
                                   @Param("limit") int limit);

    long countByUser(@Param("userId") String userId, @Param("status") String status);

    /**
     * Transición CONDICONAL: sólo cancela si está CONFIRMED y es del usuario.
     * @return filas afectadas (0 = inexistente, ajena o ya cancelada).
     */
    int cancelConfirmed(@Param("id") long id, @Param("userId") String userId);
}