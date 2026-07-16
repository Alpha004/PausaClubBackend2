#!/bin/bash

BROKER=localhost:9092

kafka-topics.sh --create \
--if-not-exists \
--topic pclub.financial-movement.events.v1 \
--bootstrap-server $BROKER \
--partitions 3 \
--replication-factor 1

kafka-topics.sh --create \
--if-not-exists \
--topic pclub.financial-movement.events.retry.v1 \
--bootstrap-server $BROKER \
--partitions 3 \
--replication-factor 1

kafka-topics.sh --create \
--if-not-exists \
--topic pclub.financial-movement.events.dlt.v1 \
--bootstrap-server $BROKER \
--partitions 3 \
--replication-factor 1

kafka-topics.sh --create \
--if-not-exists \
--topic pclub.report.events.v1 \
--bootstrap-server $BROKER \
--partitions 3 \
--replication-factor 1