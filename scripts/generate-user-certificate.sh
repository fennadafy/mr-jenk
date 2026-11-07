#!/bin/bash

set -a
source .env
set +a

mkdir -p certs

if [ -f "$USER_KEYSTORE_PATH" ]; then
  echo "Certificate already exists: $USER_KEYSTORE_PATH"
  exit 0
fi

keytool -genkeypair \
  -alias user-service \
  -keyalg RSA \
  -keysize 2048 \
  -storetype PKCS12 \
  -keystore "$USER_KEYSTORE_PATH" \
  -validity 365 \
  -dname "CN=user-service" \
  -ext "SAN=dns:user-service,dns:localhost,ip:127.0.0.1" \
  -storepass "$USER_KEYSTORE_PASSWORD" \
  -keypass "$USER_KEYSTORE_PASSWORD"