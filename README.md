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
- automatic Kibana bootstrap to create the Data View for the demo logs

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

## Generate Traffic

Useful endpoints:

- `GET /api/demo/ok`
- `GET /api/demo/slow`
- `GET /api/demo/error`
- `GET /api/demo/random`

Example:

```powershell
Invoke-WebRequest http://localhost:8080/api/demo/ok
Invoke-WebRequest http://localhost:8080/api/demo/error
```

## Verify Logs in Elasticsearch

Check that documents are being indexed:

```powershell
Invoke-RestMethod http://localhost:9200/demo-api-logs/_search
```

The indexed documents use `@timestamp` as the time field and include request metadata such as method, path, status code, duration and request ID.

## Open Kibana

Open:

```text
http://localhost:5601
```

The Data View is created automatically during Docker startup with:

- Index pattern: `demo-api-logs*`
- Time field: `@timestamp`

After that, open Discover and call the demo endpoints again to explore the indexed logs.

## Re-run Kibana Bootstrap Manually

If you need to recreate the Data View without rebuilding the whole stack:

```powershell
docker compose -f src/test/resources/docker/docker-compose.yml run --rm kibana-bootstrap
```

The bootstrap script is idempotent, so running it multiple times does not break the environment.

## Notes

- Each request includes an `X-Request-Id` header.
- Responses use a common JSON structure for success and error cases.
- Each request generates a structured log line locally and also sends the event to Elasticsearch.
- If Elasticsearch is unavailable, the API still responds normally and the ingestion failure is only logged locally.
