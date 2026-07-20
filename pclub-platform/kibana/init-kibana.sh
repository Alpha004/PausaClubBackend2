#!/bin/bash
set -e

KIBANA_HOST="${KIBANA_HOST:-http://pclub-kibana:5601}"
MAX_RETRIES=60
RETRY_INTERVAL=5

echo "Waiting for Kibana to be ready at ${KIBANA_HOST}..."

for i in $(seq 1 $MAX_RETRIES); do
  if curl -s -f "${KIBANA_HOST}/api/status" > /dev/null 2>&1; then
    STATUS=$(curl -s "${KIBANA_HOST}/api/status" | grep -o '"overall":{[^}]*}' | head -1)
    if echo "$STATUS" | grep -q '"level":"available"'; then
      echo "Kibana is ready!"
      break
    fi
  fi
  echo "Attempt ${i}/${MAX_RETRIES} - Kibana not ready, retrying in ${RETRY_INTERVAL}s..."
  sleep $RETRY_INTERVAL
done

if [ $i -eq $MAX_RETRIES ]; then
  echo "ERROR: Kibana did not become ready after $((MAX_RETRIES * RETRY_INTERVAL))s"
  exit 1
fi

echo "Importing OTEL data views..."
RESULT=$(curl -s -X POST "${KIBANA_HOST}/api/saved_objects/_import?overwrite=true" \
  -H "kbn-xsrf: true" \
  --form "file=@/tmp/otel-data-views.ndjson")

echo "$RESULT"
echo "Kibana OTEL setup complete!"
