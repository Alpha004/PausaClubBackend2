#!/bin/bash
set -e

BOOTSTRAP_SERVER=kafka:9094

echo "Esperando a que Kafka este disponible..."
until kafka-topics --bootstrap-server $BOOTSTRAP_SERVER --list > /dev/null 2>&1; do
  sleep 2
done
echo "Kafka esta listo!"

echo ""
echo "=== Creando topics internos de Debezium ==="

# Topics internos de Debezium Connect (compaction habilitada)
for TOPIC in pclub-debezium-configs pclub-debezium-offsets pclub-debezium-status pclub-schema-changes; do
  if kafka-topics --bootstrap-server $BOOTSTRAP_SERVER --list | grep -q "^${TOPIC}$"; then
    echo "Topic $TOPIC ya existe, omitiendo..."
  else
    echo "Creando topic $TOPIC..."
    kafka-topics --bootstrap-server $BOOTSTRAP_SERVER \
      --create \
      --topic $TOPIC \
      --partitions 1 \
      --replication-factor 1 \
      --config cleanup.policy=compact
  fi
done

echo ""
echo "=== Creando topics de la aplicacion ==="

# Topics de eventos del dominio
for TOPIC in events.v1 events.retry.v1 events.dlt.v1; do
  if kafka-topics --bootstrap-server $BOOTSTRAP_SERVER --list | grep -q "^${TOPIC}$"; then
    echo "Topic $TOPIC ya existe, omitiendo..."
  else
    echo "Creando topic $TOPIC..."
    kafka-topics --bootstrap-server $BOOTSTRAP_SERVER \
      --create \
      --topic $TOPIC \
      --partitions 3 \
      --replication-factor 1
  fi
done

echo ""
echo "=== Topics creados ==="
kafka-topics --bootstrap-server $BOOTSTRAP_SERVER --list
echo ""
echo "Init completado!"
