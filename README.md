# lab-reliable-booking-system

REST service para reservas confiables de eventos con Java 17 + Spring Boot 3:
- **Sin sobreventa**: guarda atómica en `events.reserved_count` con `CHECK`.
- **Idempotencia**: requerido `Idempotency-Key` (UUID); índice unique y lógica replay.
- **Seguridad**: autenticación básica para desarrollo; JWT para producción.
- **Páginación** de eventos y reservas del usuario.

## Stack

- Java 17 (Temurin JDK 17)
- Spring Boot 3.5.16
- MyBatis + PostgreSQL + Flyway migrations
- Maven 3.9.9

## Construir

```bat
set JAVA_HOME=C:\Users\ikera\.jdks\temurin-17
call "C:\Users\ikera\.dev-tools\apache-maven-3.9.9\bin\mvn.cmd" clean package -DskipTests
```

Esto genera `target/lab-reliable-booking-system-0.1.0.jar`.

## Ejecutar localmente

```bat
java -jar target/lab-reliable-booking-system-0.1.0.jar
```

La aplicación se inicia en `http://localhost:8080`.

## Levantar con Docker Compose

```bat
docker compose up --build -d
```

Configuración de variables de entorno:

```bat
# PostgreSQL (opcional: usar el servicio existente en puerto 5433)
POSTGRES_HOST=localhost
POSTGRES_PORT=5433
POSTGRES_USER=iker
POSTGRES_PASSWORD=lab123
POSTGRES_DB=backend_lab
```

## Ejecutar pruebas unitarias

```bat
set JAVA_HOME=C:\Users\ikera\.jdks\temurin-17
call "C:\Users\ikera\.dev-tools\apache-maven-3.9.9\bin\mvn.cmd" test
```

## Endpoints públicos (sin autenticación)

| Método | Ruta                          | Descripción               |
|--------|-------------------------------|---------------------------|
| GET    | `/api/v1/events`             | Listado paginado de eventos  |
| GET    | `/api/v1/events/{id}`        | Obtener evento por ID     |

## Endpoints protegidos (requieren autenticación)

Para pruebas, la autenticación se hace con `Authorization: Bearer <token>` o usando las cabecras HTTP del navegador. En producción, el token será un JWT HS256 firmado con `app.jwt.secret`.

| Método | Ruta                                                | Descripción                     |
|--------|-----------------------------------------------------|---------------------------------|
| POST   | `/api/v1/events/{eventId}/reservations`           | Crear reserva (requiere auth)  |
| GET    | `/api/v1/reservations?status=CONFIRMED`            | Listar mis reservas             |
| POST   | `/api/v1/reservations/{id}/cancel`                 | Cancelar reserva                |

## Ejemplo de petición (crear reserva con autenticación)

```bash
curl -X POST http://localhost:8080/api/v1/events/1/reservations \
  -H 'Authorization: Bearer <token_jwt>' \
  -H 'Idempotency-Key: 00000000-0000-4000-8000-000000000001' \
  -d '{"eventId": 1}'
```

## Construir Docker image (opcional)

```bat
docker build -f docker/Dockerfile -t lab-reliable-booking-system .
docker run -p 8080:8080 --env-file .env lab-reliable-booking-system
```

## Licencia

MIT
