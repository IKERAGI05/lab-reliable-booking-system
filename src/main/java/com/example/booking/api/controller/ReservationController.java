package com.example.booking.api.controller;

import com.example.booking.api.dto.PageResponse;
import com.example.booking.api.dto.ReservationResponse;
import com.example.booking.api.exception.ApiException;
import com.example.booking.service.ReservationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.security.Principal;
import java.util.UUID;

/**
 * Reservas del usuario autenticado (identidad = claim {@code sub} del JWT).
 *
 * <p>Idempotencia: el cliente debe enviar {@code Idempotency-Key: <UUID>} en
 * cada POST de creación. Reintentos con la misma clave devuelven la misma
 * reserva (200 en replay, 201 en primera creación).
 */
@RestController
@RequestMapping("/api/v1")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping("/events/{eventId}/reservations")
    public ResponseEntity<ReservationResponse> create(@PathVariable long eventId,
                                                      @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKeyHeader,
                                                      Principal principal) {
        UUID key = parseIdempotencyKey(idempotencyKeyHeader);
        ReservationService.CreateOutcome outcome =
                reservationService.create(eventId, principal.getName(), key);

        ReservationResponse body = ReservationResponse.from(outcome.reservation());
        if (outcome.replay()) {
            // Retry idempotente: misma reserva ya creada.
            return ResponseEntity.ok(body);
        }
        return ResponseEntity.created(URI.create("/api/v1/reservations/" + body.id())).body(body);
    }

    @GetMapping("/reservations")
    public PageResponse<ReservationResponse> listMine(@RequestParam(required = false) String status,
                                                      @RequestParam(defaultValue = "0") int page,
                                                      @RequestParam(defaultValue = "20") int size,
                                                      Principal principal) {
        return reservationService.listMine(principal.getName(), status, page, size);
    }

    @PostMapping("/reservations/{id}/cancel")
    public ReservationResponse cancel(@PathVariable long id, Principal principal) {
        return reservationService.cancel(id, principal.getName());
    }

    private static UUID parseIdempotencyKey(String header) {
        if (header == null || header.isBlank()) {
            throw ApiException.idempotencyKeyRequired();
        }
        try {
            return UUID.fromString(header.trim());
        } catch (IllegalArgumentException e) {
            throw ApiException.idempotencyKeyRequired();
        }
    }
}
