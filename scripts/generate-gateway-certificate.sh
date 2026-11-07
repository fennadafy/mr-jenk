#!/bin/bash


# Load environment variables
set -a
source .env
set +a

# Create certificates directory
mkdir -p certs

# Check whether the certificate already exists
if [ -f "$GATEWAY_KEYSTORE_PATH" ]; then
  echo "Certificate already exists: $GATEWAY_KEYSTORE_PATH"
  exit 0
fi

# Generate Gateway certificate
keytool -genkeypair \
  -alias gateway \
  -keyalg RSA \
  -keysize 2048 \
  -storetype PKCS12 \
  -keystore "$GATEWAY_KEYSTORE_PATH" \
  -validity 365 \
  -dname "CN=localhost" \
  -ext "SAN=dns:localhost,ip:127.0.0.1" \
  -storepass "$GATEWAY_KEYSTORE_PASSWORD" \
  -keypass "$GATEWAY_KEYSTORE_PASSWORD"

echo "Gateway certificate created successfully"