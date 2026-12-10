#!/bin/bash

set -e

BOOTSTRAP_SERVER="kafka:19092"

echo "Waiting for Kafka..."

until /opt/kafka/bin/kafka-topics.sh \
    --bootstrap-server "$BOOTSTRAP_SERVER" \
    --list >/dev/null 2>&1; do
    sleep 2
done

echo "Kafka is ready."

echo "Creating topics..."

/opt/kafka/bin/kafka-topics.sh \
    --create \
    --if-not-exists \
    --topic product.deleted \
    --bootstrap-server "$BOOTSTRAP_SERVER" \
    --partitions 1 \
    --replication-factor 1

echo "Kafka initialization completed."