# Kibana Dashboards - Demo API Observability

## 📦 Contenido

Este archivo `export.ndjson` contiene todos los objetos necesarios de Kibana para la PoC de observabilidad:

- Dashboards
- Visualizaciones (Lens)
- Saved Searches (Discover)
- Data Views

Permite reproducir rápidamente el entorno de análisis sin tener que crear dashboards manualmente.

---

## 🚀 Requisitos

Antes de importar:

1. Tener levantado el stack:
   - Elasticsearch
   - Kibana

2. Tener acceso a Kibana (por defecto):
http://localhost:5601

---

## 📥 Cómo importar los dashboards

1. Ir a:
Stack Management → Saved Objects

2. Pulsar:
Import

3. Subir el archivo:
export.ndjson

4. Marcar:
Automatically overwrite conflicts

5. Confirmar importación

---

## ⚠️ Importante

- Este archivo NO contiene datos.
- Solo configura la capa de visualización.
- Los datos aparecerán cuando la API genere tráfico.

---

## ▶️ Generar datos

Arrancar la API y ejecutar endpoints:

- /api/demo/ok
- /api/demo/error
- /api/demo/slow
- /api/demo/random
- /api/demo/position

---

## 📊 Dashboards incluidos

### 🟦 Overview
Visión general del sistema:
- Requests por minuto
- Errores
- Latencia (avg + p95)
- Top endpoints

---

### 🟨 Tracing
Análisis de flujos funcionales:
- Top traces por latencia
- Errores por trace.id
- Tabla de flujo (trace.id + service.name)

---

### 🟩 Health
Estado de servicios:
- Servicios DOWN
- Estado por servicio (semáforo)
- Evolución de fallos

---

## 🔍 Cómo usarlo

### Flujo típico de análisis

1. Dashboard Overview:
   - detectar anomalías

2. Dashboard Tracing:
   - identificar trace problemático

3. Filtrar por:
trace.id

4. Analizar flujo en tabla

5. Dashboard Health:
   - verificar estado de servicios

---

## 🧠 Conceptos clave

- trace.id: identifica un flujo completo
- service.name: servicio lógico
- health.status: estado del servicio (UP, DOWN, DEGRADED)

---

## 🛠️ Troubleshooting

### No aparecen datos
- Asegúrate de haber ejecutado endpoints
- Verifica índices:
  - demo-api-logs*
  - demo-api-health*

### Dashboards vacíos
- Comprueba que los Data Views existen
- Ajusta el rango temporal (últimos 15 min)

---

## 🎯 Objetivo

Este setup permite practicar:

- Observabilidad basada en logs
- Correlación por trace.id
- Análisis de flujos sin APM
- Estado de servicios

