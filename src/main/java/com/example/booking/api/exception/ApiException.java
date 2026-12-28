package com.example.booking.api.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepción de negocio transportable a la capa web.
 * Se mapea a un ProblemDetail (RFC 7807) en {@code GlobalExceptionHandler}.
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String code;

    public ApiException(HttpStatus status, String code, String detail) {
        super(detail);
        this.status = status;
        this.code = code;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }

    // ---- Fábricas de errores del dominio ----

    public static ApiException eventNotFound(long eventId) {
        return new ApiException(HttpStatus.NOT_FOUND, "EVENT_NOT_FOUND",
                "Event %d does not exist".formatted(eventId));
    }

    public static ApiException eventFull(long eventId) {
        return new ApiException(HttpStatus.CONFLICT, "EVENT_FULL",
                "Event %d has no available seats".formatted(eventId));
    }

    public static ApiException reservationNotFound(long reservationId) {
        return new ApiException(HttpStatus.NOT_FOUND, "RESERVATION_NOT_FOUND",
                "Reservation %d does not exist or is not owned by the caller".formatted(reservationId));
    }

    public static ApiException userAlreadyBooked(long eventId, String userId) {
        return new ApiException(HttpStatus.CONFLICT, "USER_ALREADY_BOOKED",
                "User '%s' already has an active reservation for event %d".formatted(userId, eventId));
    }

    public static ApiException idempotencyKeyMismatch() {
        return new ApiException(HttpStatus.CONFLICT, "IDEMPOTENCY_KEY_MISMATCH",
                "Idempotency-Key was already used with a different user or event");
    }

    public static ApiException idempotencyKeyRequired() {
        return new ApiException(HttpStatus.BAD_REQUEST, "IDEMPOTENCY_KEY_REQUIRED",
                "Header 'Idempotency-Key' (UUID) is required");
    }
}
