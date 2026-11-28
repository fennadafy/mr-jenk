
#!/bin/bash


# TODO READ 
set -euo pipefail

# ------------------------------------------
# 1. Locate project root and load .env
# ------------------------------------------

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

if [ ! -f .env ]; then
    echo "ERROR: .env file not found."
    exit 1
fi

set -a
source .env
set +a

CERT_DIR="$ROOT_DIR/certs"

mkdir -p "$CERT_DIR"
chmod 700 "$CERT_DIR"

# ------------------------------------------
# 2. Check required tools and variables
# ------------------------------------------

command -v openssl >/dev/null 2>&1 || {
    echo "ERROR: OpenSSL is not installed."
    exit 1
}

command -v keytool >/dev/null 2>&1 || {
    echo "ERROR: keytool is not installed. Install a JDK."
    exit 1
}

required_vars=(
    CA_KEY_PASSWORD
    GATEWAY_KEYSTORE_PASSWORD
    USER_KEYSTORE_PASSWORD
    PRODUCT_KEYSTORE_PASSWORD
    MEDIA_KEYSTORE_PASSWORD
    TRUSTSTORE_PASSWORD
)

for var in "${required_vars[@]}"; do
    if [ -z "${!var:-}" ]; then
        echo "ERROR: Missing variable $var in .env"
        exit 1
    fi
done

# ------------------------------------------
# 3. Generate the CA (only once)
# ------------------------------------------

if [ -f "$CERT_DIR/ca.key" ] && [ -f "$CERT_DIR/ca.crt" ]; then

    echo "CA already exists. Reusing it."

elif [ ! -e "$CERT_DIR/ca.key" ] && [ ! -e "$CERT_DIR/ca.crt" ]; then

    echo "Generating Buy01 Development CA..."

    openssl req -x509 -newkey rsa:4096 \
        -keyout "$CERT_DIR/ca.key" \
        -out "$CERT_DIR/ca.crt" \
        -days 3650 \
        -sha256 \
        -passout env:CA_KEY_PASSWORD \
        -subj "/CN=Buy01 Dev CA/O=Buy01" \
        -addext "basicConstraints=critical,CA:TRUE,pathlen:0" \
        -addext "keyUsage=critical,keyCertSign,cRLSign"

    chmod 600  "$CERT_DIR/ca.key"

    echo "CA created successfully."

else
    echo "ERROR: Only one of ca.key or ca.crt exists."
    echo "Check your CA files before continuing."
    exit 1
fi

# ------------------------------------------
# 4. Function to generate a service certificate
# ------------------------------------------

generate_service_certificate() {

    local SERVICE="$1"
    local DNS_NAME="$2"
    local PASSWORD_VAR="$3"

    local KEYSTORE="$CERT_DIR/$SERVICE.p12"
    local CERT="$CERT_DIR/$SERVICE.crt"

    echo ""
    echo "Generating certificate for $SERVICE..."

    # Avoid overwriting existing certificates.
    if [ -f "$KEYSTORE" ]; then
        echo "Already exists: $KEYSTORE"
        return
    fi

    local TEMP_DIR
    TEMP_DIR="$(mktemp -d "$CERT_DIR/.tmp.XXXXXX")"

    # Remove temporary private key, CSR and extensions.
    trap 'rm -rf "$TEMP_DIR"' RETURN

    # Generate private key and CSR.
    openssl req -new -newkey rsa:2048 -nodes \
        -keyout "$TEMP_DIR/service.key" \
        -out "$TEMP_DIR/service.csr" \
        -subj "/CN=$DNS_NAME/O=Buy01"

    # Define certificate extensions.
    cat > "$TEMP_DIR/service.ext" <<EOF
subjectAltName=DNS:localhost,DNS:$DNS_NAME,IP:127.0.0.1
basicConstraints=critical,CA:FALSE
keyUsage=critical,digitalSignature,keyEncipherment
extendedKeyUsage=serverAuth
EOF

    # Sign the service certificate using our CA.
    openssl x509 -req \
        -in "$TEMP_DIR/service.csr" \
        -CA "$CERT_DIR/ca.crt" \
        -CAkey "$CERT_DIR/ca.key" \
        -passin env:CA_KEY_PASSWORD \
        -CAcreateserial \
        -out "$CERT" \
        -days 365 \
        -sha256 \
        -extfile "$TEMP_DIR/service.ext"

    # Export certificate and private key into PKCS12.
    openssl pkcs12 -export \
        -name "$SERVICE" \
        -inkey "$TEMP_DIR/service.key" \
        -in "$CERT" \
        -certfile "$CERT_DIR/ca.crt" \
        -out "$KEYSTORE" \
        -passout "env:$PASSWORD_VAR"

    # The CA and first leaf certificate can be generated in the same second.
    # In that case the leaf's notBefore may precede the CA's by one second.
    # Retry briefly so OpenSSL verifies once both certificates are valid.
    local attempt
    for attempt in 1 2 3 4 5; do
        if openssl verify -CAfile "$CERT_DIR/ca.crt" "$CERT" >/dev/null 2>&1; then
            echo "$CERT: OK"
            break
        fi

        if [ "$attempt" -eq 5 ]; then
            echo "ERROR: Certificate verification failed for $CERT. Check system time and certificate dates." >&2
            openssl verify -CAfile "$CERT_DIR/ca.crt" "$CERT" >&2 || true
            return 1
        fi

        sleep 1
    done

    chmod 644 "$KEYSTORE"

    echo "$SERVICE certificate created successfully."
}

# ------------------------------------------
# 5. Generate all four service certificates
# ------------------------------------------

generate_service_certificate \
    "gateway" \
    "api-gateway" \
    "GATEWAY_KEYSTORE_PASSWORD"

generate_service_certificate \
    "user-service" \
    "user-service" \
    "USER_KEYSTORE_PASSWORD"

generate_service_certificate \
    "product-service" \
    "product-service" \
    "PRODUCT_KEYSTORE_PASSWORD"

generate_service_certificate \
    "media-service" \
    "media-service" \
    "MEDIA_KEYSTORE_PASSWORD"

# ------------------------------------------
# 6. Create a shared truststore
# ------------------------------------------

echo ""
echo "Creating shared Buy01 truststore..."

TRUSTSTORE="$CERT_DIR/buy01-truststore.p12"

if [ -f "$TRUSTSTORE" ]; then
    keytool -delete \
        -alias buy01-dev-ca \
        -keystore "$TRUSTSTORE" \
        -storetype PKCS12 \
        -storepass "$TRUSTSTORE_PASSWORD"
fi

keytool -importcert \
    -alias buy01-dev-ca \
    -file "$CERT_DIR/ca.crt" \
    -keystore "$TRUSTSTORE" \
    -storetype PKCS12 \
    -storepass "$TRUSTSTORE_PASSWORD" \
    -noprompt

chmod 644 "$TRUSTSTORE"

echo "Truststore created or refreshed successfully."

# ------------------------------------------
# 7. Finish
# ------------------------------------------

echo ""
echo "======================================"
echo " Buy01 development certificates ready"
echo "======================================"

ls -lh "$CERT_DIR"
