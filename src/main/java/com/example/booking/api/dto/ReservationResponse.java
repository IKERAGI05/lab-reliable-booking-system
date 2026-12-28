package com.example.booking.api.dto;

import com.example.booking.domain.Reservation;

import java.time.OffsetDateTime;
import java.util.UUID;

/** Proyección pública de una reserva. */
public record ReservationResponse(
        Long id,
        Long eventId,
        String userId,
        String idempotencyKey, // UUID como texto en el registro
        String status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static ReservationResponse from(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getEventId(),
                reservation.getUserId(),
                reservation.getIdempotencyKey() != null ? reservation.getIdempotencyKey().toString() : null,
                reservation.getStatus().name(),
                reservation.getCreatedAt(),
                reservation.getUpdatedAt()
        );
    }
}
