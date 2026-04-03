#!/bin/sh

set -eu

KIBANA_URL="${KIBANA_URL:-http://kibana:5601}"
TIME_FIELD_NAME="${TIME_FIELD_NAME:-@timestamp}"
MAX_ATTEMPTS="${MAX_ATTEMPTS:-30}"
SLEEP_SECONDS="${SLEEP_SECONDS:-5}"
DATA_VIEWS="${DATA_VIEWS:-demo-api-logs*,demo-api-health*}"

echo "Waiting for Kibana at ${KIBANA_URL}..."

attempt=1
while [ "$attempt" -le "$MAX_ATTEMPTS" ]; do
  status_code="$(curl -s -o /dev/null -w "%{http_code}" "${KIBANA_URL}/api/status" || true)"
  if [ "$status_code" = "200" ]; then
    echo "Kibana is available."
    break
  fi

  echo "Kibana not ready yet (attempt ${attempt}/${MAX_ATTEMPTS}, status ${status_code})."
  attempt=$((attempt + 1))
  sleep "$SLEEP_SECONDS"
done

if [ "$attempt" -gt "$MAX_ATTEMPTS" ]; then
  echo "Kibana did not become ready in time."
  exit 1
fi

create_data_view() {
  data_view_title="$1"

  existing_count="$(curl -s "${KIBANA_URL}/api/saved_objects/_find?type=index-pattern&search_fields=title&search=${data_view_title}" \
    -H "kbn-xsrf: true" \
    | sed -n 's/.*"total":[[:space:]]*\([0-9][0-9]*\).*/\1/p' \
    | head -n 1)"

  if [ "${existing_count:-0}" -gt 0 ]; then
    echo "Data View already exists: ${data_view_title}"
    return 0
  fi

  response_code="$(curl -s -o /tmp/kibana-bootstrap-response.json -w "%{http_code}" \
    -X POST "${KIBANA_URL}/api/data_views/data_view" \
    -H "Content-Type: application/json" \
    -H "kbn-xsrf: true" \
    -d "{
      \"data_view\": {
        \"title\": \"${data_view_title}\",
        \"timeFieldName\": \"${TIME_FIELD_NAME}\"
      }
    }")"

  if [ "$response_code" = "200" ] || [ "$response_code" = "201" ]; then
    echo "Data View created: ${data_view_title}"
    return 0
  fi

  echo "Failed to create Data View ${data_view_title}. HTTP status: ${response_code}"
  cat /tmp/kibana-bootstrap-response.json
  return 1
}

OLD_IFS="$IFS"
IFS=','
set -- $DATA_VIEWS
IFS="$OLD_IFS"

for data_view_title in "$@"; do
  create_data_view "$data_view_title"
done
