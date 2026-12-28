package com.example.booking.api.dto;

import com.example.booking.domain.Event;

import java.time.OffsetDateTime;

/** Proyección pública de un evento. */
public record EventResponse(
        Long id,
        String name,
        String description,
        int capacity,
        int reservedCount,
        int available,
        OffsetDateTime startsAt
) {
    public static EventResponse from(Event event) {
        return new EventResponse(
                event.getId(),
                event.getName(),
                event.getDescription(),
                event.getCapacity(),
                event.getReservedCount(),
                event.getCapacity() - event.getReservedCount(),
                event.getStartsAt()
        );
    }
}
