#!/bin/bash

set -a
source .env
set +a

mkdir -p certs

if [ -f "$MEDIA_KEYSTORE_PATH" ]; then
  echo "Certificate already exists: $MEDIA_KEYSTORE_PATH"
  exit 0
fi

keytool -genkeypair \
  -alias media-service \
  -keyalg RSA \
  -keysize 2048 \
  -storetype PKCS12 \
  -keystore "$MEDIA_KEYSTORE_PATH" \
  -validity 365 \
  -dname "CN=media-service" \
  -ext "SAN=dns:media-service,dns:localhost,ip:127.0.0.1" \
  -storepass "$MEDIA_KEYSTORE_PASSWORD" \
  -keypass "$MEDIA_KEYSTORE_PASSWORD"