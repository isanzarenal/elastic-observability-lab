# Elastic Observability Lab

A hands-on observability playground built with Spring Boot, Elasticsearch and Kibana.

This project demonstrates how to design and use observability without relying on full APM solutions, focusing instead on logs, correlation, and dashboards.

---

## 🚀 What You Can Do With This Project

- Generate realistic traffic and failures
- Correlate events using `trace.id`
- Follow a full request flow across multiple logical services
- Detect errors, latency issues, and degraded services
- Explore data using Kibana dashboards and Discover
- Understand observability workflows used in real systems

---

## 🧠 Concepts Covered

- Structured logging
- Correlation using `trace.id`
- Latency analysis (avg vs p95 mindset)
- Health monitoring
- Dashboard-driven investigation
- Observability workflow:
  ```
  detect → filter → investigate → understand
  ```

---

## 🏗️ Architecture

- Single Spring Boot application simulating multiple logical services
- Elasticsearch for storage
- Kibana for visualization
- Docker for local reproducibility

Logical services simulated:

- gateway
- position
- cards
- loans
- deposits
- transfers

---

## ▶️ Getting Started

### Requirements

- Java 21
- Maven
- Docker

---

### Start Elasticsearch and Kibana

```bash
docker compose -f src/test/resources/docker/docker-compose.yml up -d
```

Services:

- Elasticsearch: http://localhost:9200
- Kibana: http://localhost:5601

---

### Run the API

```bash
./mvnw spring-boot:run
```

Application:

http://localhost:8080

---

## 🧪 Generate Traffic

```bash
curl http://localhost:8080/api/demo/ok
curl http://localhost:8080/api/demo/error
curl http://localhost:8080/api/demo/slow
curl http://localhost:8080/api/demo/random
curl http://localhost:8080/api/demo/position
```

---

## 📊 Kibana Usage

Open Kibana:

http://localhost:5601

### Data Views

- demo-api-logs*
- demo-api-health*

---

## 🔍 Example Workflows

### 1. Detect a problem

- Open **Overview dashboard**
- Look for:
  - error spikes
  - latency increase

---

### 2. Identify problematic flow

- Go to **Tracing dashboard**
- Find slow or failing `trace.id`

---

### 3. Investigate

- Filter by:
  ```
  trace.id: "<value>"
  ```
- Inspect flow across services:
  - service.name
  - event.action
  - duration_ms

---

### 4. Check system health

- Open **Health dashboard**
- Identify:
  - services DOWN
  - degraded services

---

## 🔗 Trace Model

- `X-Trace-Id`: identifies a full functional flow
- `X-Request-Id`: identifies a single request

If no trace is provided, the system generates one automatically.

---

## 📦 Elasticsearch Indices

- Logs / flows: `demo-api-logs`
- Health: `demo-api-health`

---

## 📁 Dashboards

Prebuilt dashboards are available:

```
observability/kibana/export.ndjson
```

### Import

1. Go to Kibana → Stack Management → Saved Objects
2. Import the file
3. Enable overwrite conflicts

---

## 🧠 Why This Project Matters

This project focuses on **practical observability**:

- Not just collecting data
- But understanding systems

It shows how to:

- Detect issues early
- Correlate events across services
- Investigate problems efficiently
- Design meaningful dashboards

---

## ⚠️ Notes

- Data is generated only when API is called
- Dashboards require recent data (adjust time range)
- Removing Docker volumes deletes all stored data

---

## 🚀 Next Steps (Optional)

- Add APM (Elastic APM or OpenTelemetry)
- Add alerting
- Simulate real distributed services
- Automate dashboard import

