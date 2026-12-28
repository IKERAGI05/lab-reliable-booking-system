-- =====================================================================
-- V1__init.sql — Modelo de datos del servicio de reservas
--
-- Garantías de integridad a nivel de BD (independientes de la réplica):
--   * No sobreventa:  CHECK (reserved_count <= capacity) + guarda atómica
--                     en el UPDATE de capacidad (ver EventMapper.xml).
--   * Idempotencia:   UNIQUE (idempotency_key).
--   * Máx. 1 reserva activa por usuario/evento: índice unique parcial.
-- =====================================================================

CREATE TABLE events (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name           TEXT        NOT NULL,
    description    TEXT,
    capacity       INTEGER     NOT NULL CHECK (capacity > 0),
    reserved_count INTEGER     NOT NULL DEFAULT 0
                   CHECK (reserved_count >= 0 AND reserved_count <= capacity),
    starts_at      TIMESTAMPTZ NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE reservations (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    event_id        BIGINT NOT NULL REFERENCES events (id),
    user_id         TEXT   NOT NULL,
    idempotency_key UUID   NOT NULL,
    status          TEXT   NOT NULL DEFAULT 'CONFIRMED'
                    CHECK (status IN ('CONFIRMED', 'CANCELLED')),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Idempotencia: una clave de idempotencia sólo puede existir una vez.
-- PostgreSQL serializa los INSERT concurrentes con la misma clave sobre el
-- índice unique: el segundo bloquea hasta que el primero commitea/rollbacea.
CREATE UNIQUE INDEX uq_reservations_idempotency_key ON reservations (idempotency_key);

-- Regla de negocio: máx. 1 reserva activa (CONFIRMED) por usuario y evento.
-- Red de seguridad adicional: impita dobles reservas del mismo usuario aunque
-- el cliente no reutilice la clave de idempotencia. Funciona en cualquier réplica.
CREATE UNIQUE INDEX uq_active_reservation_per_user_event
    ON reservations (event_id, user_id)
    WHERE status = 'CONFIRMED';

CREATE INDEX idx_reservations_event_status ON reservations (event_id, status);
CREATE INDEX idx_reservations_user          ON reservations (user_id);