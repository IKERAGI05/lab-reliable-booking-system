-- V2__seed_events.sql — Eventos de ejemplo para desarrollo/pruebas.
-- Las fechas se calculan relativas a now() para que no caduquen.

INSERT INTO events (name, description, capacity, starts_at) VALUES
    ('Conferencia de Arquitectura Concurrente', 'Charla sobre patrones de concurrencia y locks distribuidos.', 50, now() + interval '7 days'),
    ('Taller de PostgreSQL para Alta Carga',    'Replicación, bloqueo de filas y tuning de consultas.',       10, now() + interval '14 days'),
    ('Meetup de APIs REST idempotentes',         'Diseño de API: claves de idempotencia y reintentos seguros.', 100, now() + interval '30 days');