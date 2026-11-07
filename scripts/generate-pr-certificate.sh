#!/bin/bash

set -a
source .env
set +a

mkdir -p certs

if [ -f "$PRODUCT_KEYSTORE_PATH" ]; then
  echo "Certificate already exists: $PRODUCT_KEYSTORE_PATH"
  exit 0
fi

keytool -genkeypair \
  -alias product-service \
  -keyalg RSA \
  -keysize 2048 \
  -storetype PKCS12 \
  -keystore "$PRODUCT_KEYSTORE_PATH" \
  -validity 365 \
  -dname "CN=product-service" \
  -ext "SAN=dns:product-service,dns:localhost,ip:127.0.0.1" \
  -storepass "$PRODUCT_KEYSTORE_PASSWORD" \
  -keypass "$PRODUCT_KEYSTORE_PASSWORD"