# Elastic Observability Lab

Demo API built with Spring Boot to generate predictable traffic for local observability exercises.

## Requirements

- Java 21
- Maven

## Run

```bash
./mvnw spring-boot:run
```

Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

The application starts on `http://localhost:8080`.

## Main Endpoints

- `GET /api/demo/ok`
- `GET /api/demo/slow`
- `GET /api/demo/error`
- `GET /api/demo/random`
- `GET /actuator/health`
- `GET /actuator/info`
- `GET /actuator/metrics`

## Notes

- Each request includes an `X-Request-Id` header.
- Responses use a common JSON structure for success and error cases.
- Each request generates a structured log line with duration, status and outcome.
