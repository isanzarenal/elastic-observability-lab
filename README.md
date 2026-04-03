# Elastic Observability Lab

Demo API built with Spring Boot to generate predictable traffic for local observability exercises.

## Requirements

- Java 21
- Maven
- Docker

## Start Elasticsearch and Kibana

From the project root:

```powershell
docker compose -f src/test/resources/docker/docker-compose.yml up -d
```

Services:

- Elasticsearch: `http://localhost:9200`
- Kibana: `http://localhost:5601`

The Docker stack includes:

- persistent Elasticsearch storage
- persistent Kibana storage
- automatic Kibana bootstrap for the main Data Views

## Persistence Notes

Normal shutdown keeps data and Kibana saved objects:

```powershell
docker compose -f src/test/resources/docker/docker-compose.yml down
```

If you remove volumes, stored documents and Kibana configuration are deleted:

```powershell
docker compose -f src/test/resources/docker/docker-compose.yml down -v
```

## Run the API

```powershell
.\mvnw.cmd spring-boot:run
```

The application starts on `http://localhost:8080`.

## Main Endpoints

- `GET /api/demo/ok`
- `GET /api/demo/slow`
- `GET /api/demo/error`
- `GET /api/demo/random`
- `GET /api/demo/position`

Example traffic:

```powershell
Invoke-WebRequest http://localhost:8080/api/demo/ok
Invoke-WebRequest http://localhost:8080/api/demo/error
Invoke-WebRequest http://localhost:8080/api/demo/position
```

## Trace ID in This PoC

- `X-Request-Id` identifies the local HTTP request.
- `X-Trace-Id` identifies the full functional flow.
- If `X-Trace-Id` is not provided, the application generates one automatically.
- The API returns both IDs in headers and JSON responses.

For `/api/demo/position`, the same `trace.id` is reused across multiple events so you can follow one functional flow in Kibana.

## Logical Services Simulated

The application stays as a single Spring Boot process but simulates these logical services:

- `gateway`
- `position`
- `cards`
- `loans`
- `deposits`
- `transfers`

`/api/demo/position` triggers a composed flow across those logical services and produces correlated events in Elasticsearch.

## Elasticsearch Indices

- Application and flow events: `demo-api-logs`
- Health events: `demo-api-health`

Quick checks:

```powershell
Invoke-RestMethod http://localhost:9200/demo-api-logs/_search
Invoke-RestMethod http://localhost:9200/demo-api-health/_search
```

## Kibana Data Views

The bootstrap creates these Data Views automatically:

- `demo-api-logs*`
- `demo-api-health*`

Both use `@timestamp` as the time field.

If you need to recreate them manually:

```powershell
docker compose -f src/test/resources/docker/docker-compose.yml run --rm kibana-bootstrap
```

The bootstrap script is idempotent.

## Explore Traces in Kibana

Open:

```text
http://localhost:5601
```

Recommended flow:

1. Open Discover with `demo-api-logs*`.
2. Call `GET /api/demo/position`.
3. Filter by `trace.id`.
4. Add fields like `service.name`, `event.action`, `outcome` and `duration_ms`.

Useful filters:

- `url.path : "/api/demo/position"`
- `service.name : "cards"`
- `event.category : "application"`
- `trace.id : "<your-trace-id>"`

## Explore Health in Kibana

Open Discover with `demo-api-health*`.

Useful filters:

- `event.category : "health"`
- `health.status : "UP"`
- `health.status : "DOWN"`
- `service.name : "loans"`

Health events are generated periodically for the configured logical services, so the index should keep receiving fresh status documents while the application is running.

## Notes

- Each request generates a structured event locally and also sends it to Elasticsearch.
- If Elasticsearch is unavailable, the API still responds normally and ingestion failures are only logged locally.
- Browser requests to `/favicon.ico` are handled with HTTP 200 to avoid noisy error traffic during manual testing.
