# CODEX_INSTRUCTIONS.md - API Demo para Observabilidad con Elastic y Kibana

## 1. Objetivo

Construir una API demo sencilla con Spring Boot cuyo propósito principal es generar datos útiles para practicar observabilidad con Elasticsearch y Kibana.

Este proyecto NO es una aplicación de negocio. Su finalidad es:
- exponer endpoints predecibles
- simular comportamiento normal, lento y erróneo
- generar logs estructurados por request
- servir como base para un laboratorio local de observabilidad

La implementación debe priorizar simplicidad, claridad y rapidez.

---

## 2. Alcance de la versión 1

Analiza primero el esqueleto del proyecto que ya existe.
Luego, implementar una primera versión mínima funcional que incluya:

- aplicación Spring Boot
- build con Maven
- Java 21
- endpoints REST básicos
- respuestas JSON homogéneas
- manejo global de excepciones
- logging estructurado por request
- Actuator habilitado
- tests básicos

NO incluir en esta fase:
- Elasticsearch
- Kibana
- Docker
- bases de datos
- autenticación

---

## 3. Stack requerido

- Java 21
- Maven
- Spring Boot
- Spring Web
- Spring Boot Actuator
- Spring Validation
- Lombok
- Spring Boot DevTools
- Spring Boot Test

---

## 4. NO incluir

No añadir en esta fase:

- Spring Security
- JPA / Hibernate
- bases de datos
- Kafka / RabbitMQ
- integración con Elasticsearch
- Docker
- integraciones externas
- sobreingeniería

---

## 5. Estructura de paquetes

Estructura recomendada:

- controller
- service
- model
- exception
- logging
- config

Clases sugeridas:

- DemoController
- DemoService
- ApiResponse
- ApiErrorResponse
- GlobalExceptionHandler
- RequestLoggingFilter

---

## 6. Endpoints requeridos

Base path: `/api/demo`

### GET /ok
- Respuesta rápida
- HTTP 200

### GET /slow
- Delay artificial entre 1 y 3 segundos
- HTTP 200

### GET /error
- Simula error controlado
- HTTP 500

### GET /random
- Comportamiento aleatorio:
  - éxito
  - lento
  - error

### Actuator
Habilitar:
- /actuator/health
- /actuator/info
- /actuator/metrics

---

## 7. Contrato de respuesta

### Respuesta exitosa

```json
{
  "timestamp": "2026-03-29T12:00:00Z",
  "path": "/api/demo/ok",
  "status": 200,
  "message": "Request procesada correctamente",
  "requestId": "id-generado"
}
```

### Respuesta de error

```json
{
  "timestamp": "2026-03-29T12:00:00Z",
  "path": "/api/demo/error",
  "status": 500,
  "error": "Internal Server Error",
  "message": "Error simulado",
  "requestId": "id-generado"
}
```

---

## 8. Request ID

Requisitos:

- leer header `X-Request-Id` si existe
- generar uno si no viene
- devolverlo en la respuesta
- incluirlo en logs

---

## 9. Logging (CRÍTICO)

Cada request debe generar un log estructurado con:

- timestamp
- nivel de log
- nombre del servicio
- entorno
- método HTTP
- path
- status code
- duración en ms
- request ID
- outcome (SUCCESS / FAILURE)

Campos recomendados:

- @timestamp
- service.name
- environment
- log.level
- message
- http.request.method
- url.path
- http.response.status_code
- duration_ms
- request.id
- outcome

Nivel:
- INFO para éxito
- ERROR para fallo

NO es necesario enviar logs a Elasticsearch todavía.

---

## 10. Manejo de errores

- implementar manejo global
- no exponer stack traces
- usar contrato JSON común
- errores controlados y claros

---

## 11. Configuración

Crear `application.yml` con:

- nombre de la app
- puerto
- actuator exposure
- info metadata

---

## 12. Estilo de código

- simple y legible
- sin sobreingeniería
- clases pequeñas
- separación controller/service
- nombres claros

---

## 13. Tests

Mínimos:

- contexto carga
- /ok devuelve 200
- /error devuelve 500
- estructura JSON correcta

---

## 14. Entregables

- proyecto Maven compilable
- clases principales
- endpoints funcionales
- logging implementado
- exception handler
- application.yml
- tests básicos
- README corto

---

## 15. Criterios de aceptación

- build correcto
- app arranca
- endpoints funcionan
- logs estructurados por request
- requestId presente
- actuator health disponible

---

## 16. Fases futuras (NO implementar ahora)

- Docker Compose con Elasticsearch y Kibana
- envío de logs a Elasticsearch
- generador de tráfico
- dashboards en Kibana
- alertas
- tracing/APM

---

## 17. Modo de trabajo para Codex

- no cambiar el alcance sin justificar
- no añadir dependencias innecesarias
- priorizar simplicidad
- dejar el proyecto compilando
- documentar decisiones no obvias brevemente
