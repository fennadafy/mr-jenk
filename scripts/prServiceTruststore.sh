#!/bin/bash

set -e

# run from the project root
cd "$(dirname "$0")/.."

# load environment variables from .env
set -a
source .env
set +a

# ensure the certificates directory exists
mkdir -p certs

# export media service's public certificate
keytool -exportcert \
  -alias media-service \
  -keystore "$MEDIA_KEYSTORE_PATH" \
  -storetype PKCS12 \
  -storepass "$MEDIA_KEYSTORE_PASSWORD" \
  -rfc \
  -file certs/media-service.crt

# import it into product service's truststore
keytool -importcert \
  -alias media-service \
  -file certs/media-service.crt \
  -keystore certs/product-truststore.jks \
  -storetype JKS \
  -storepass "$PRODUCT_TRUSTSTORE_PASSWORD" \
  -noprompt

echo "Product Service truststore created successfully"