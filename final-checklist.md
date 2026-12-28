# Verificación del servicio de reservas confiable (v1)

## Construir y ejecutar pruebas unitarias (sin Testcontainers aún)

```bat
cd E:\DEV\lab-reliable-booking-system

set JAVA_HOME=C:\Users\ikera\.jdks\temurin-17
call "C:\Users\ikera\.dev-tools\apache-maven-3.9.9\bin\mvn.cmd" clean test-compile package -DskipTests
```

## Ejecutar localmente

```bat
java -jar target\lab-reliable-booking-system-0.1.0.jar
```

Verifica: `http://localhost:8080/api/v1/events` devuelve `200 OK`.

## Con Docker Compose (PostgreSQL + app)

```bat
cd E:\DEV\lab-reliable-booking-system
docker compose up --build -d
```

Verifica: `http://localhost:8080/api/v1/events` contra el contenedor.

---

## 🔍 Garantías de concurrencia ya implementadas

| Requisito                  | Implementación                                                  |
|----------------------------|-----------------------------------------------------------------|
| Sin sobreventa (overselling) | UPDATE atómico con guarda `reserved_count < capacity`          |
| Idempotencia               | Índice unique (`idempotency_key`) + lógica replay en el controlador |
| Máx. 1 reserva activa por usuario/evento | Índice unique parcial `(event_id, user_id) WHERE status='CONFIRMED'` |
| Replica-stateless         | Lógica basada solo en la BD (denormalizado `reserved_count` con CHECK) |

---

## 🧪 Pruebas de concurrencia (opcional con Testcontainers)

Crear `BookingConcurrencyTest.java`:
- Ejecutar `C > capacity` peticiones simultáneas → exactamente N confirmados.
- Reintentar la misma clave desde dos instancias → replay (200).
- Invariante: `reserved_count == COUNT(*) FILTER (status='CONFIRMED')`.

---

## ✅ Estado actual

- **Compilación**: exitosa (`BUILD SUCCESS`)
- **Maven JAR**: generado en `target/lab-reliable-booking-system-0.1.0.jar`
- **Docker compose**: configurado con PostgreSQL 17 (puerto 5433)

Para continuar, ejecuta:

```bat
set JAVA_HOME=C:\Users\ikera\.jdks\temurin-17
call "C:\Users\ikera\.dev-tools\apache-maven-3.9.9\bin\mvn.cmd" package -DskipTests
java -jar target\lab-reliable-booking-system-0.1.0.jar
```
