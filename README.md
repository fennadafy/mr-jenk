## Running the project with Docker

### 1. Prerequisites

- Docker and Docker Compose
- OpenSSL
- A JDK (for `keytool`)

### 2. Configure environment variables

Copy the template and fill in every value:

```bash
cp .env.example .env
```

The certificate script exits if any of these are empty:
`CA_KEY_PASSWORD`, `GATEWAY_KEYSTORE_PASSWORD`, `USER_KEYSTORE_PASSWORD`,
`PRODUCT_KEYSTORE_PASSWORD`, `MEDIA_KEYSTORE_PASSWORD`, `TRUSTSTORE_PASSWORD`.

Generate strong passwords with `openssl rand -hex 16`.
Never commit `.env` or the `certs/` folder.

### 3. Generate the TLS certificates

```bash
chmod +x scripts/generate-dev-certs.sh
./scripts/generate-dev-certs.sh
```

This creates, inside `certs/`:

- a development CA (`ca.crt`, `ca.key`)
- one keystore per service (`gateway.p12`, `user-service.p12`, `product-service.p12`, `media-service.p12`)
- one shared truststore (`buy01-truststore.p12`)

The script never overwrites existing files, so it is safe to rerun.
To renew an expired service certificate (valid 365 days), delete that
service's `.p12` and `.crt` files and rerun the script.

### 4. Start the services

```bash
docker compose down --remove-orphans
docker compose up -d
```

### 5. Check that everything works

Container status:

```bash
docker compose ps --format "table {{.Service}}\t{{.Status}}\t{{.Ports}}"
```

All services started (look for a `Started ...Application` line):

```bash
for s in discovery-service api-gateway user-service product-service media-service; do
  echo "== $s"
  docker compose logs --tail=200 $s 2>&1 | grep -E "Started .*Application|APPLICATION FAILED|Application run failed|Caused by" | tail -2
done
```

Eureka registration (every service should be `UP`):

```bash
curl -s -H "Accept: application/json" http://localhost:8761/eureka/apps \
  | grep -o '"name":"[A-Z-]*"\|"status":"[A-Z]*"' | paste - -
```

Health over HTTPS:

```bash
for p in 8080 6060 8081; do
  echo -n "port $p: "
  curl -s --cacert certs/ca.crt https://localhost:$p/actuator/health || echo "FAILED"
  echo
done
```

`401` from product-service means it is running and requires a token.

MongoDB (should print `1`):

```bash
docker compose exec mongodb mongosh --quiet --eval 'db.runCommand({ping:1}).ok'
```

### 6. Troubleshooting

View the logs of one service:

```bash
docker compose logs --tail=50 <service>
```

Find the real error in a failing service:

```bash
docker compose logs <service> 2>&1 | grep -n "Caused by\|APPLICATION FAILED"
```

Rebuild and restart one service after a fix:

```bash
docker compose stop <service>
docker compose build --no-cache <service>
docker compose up -d <service>
docker compose ps <service>
docker compose logs --tail=50 <service>
```

| Error | Likely cause |
|---|---|
| `FileNotFoundException: .../*.p12` or `*.p12` | Certificates not generated, or not mounted in `docker-compose.yml` |
| `keystore password was incorrect` | `.env` password differs from the one used to create the `.p12`. Delete `certs/*.p12 certs/*.crt` (keep `ca.key` and `ca.crt`) and rerun the script |
| `PKIX path building failed` | Service is missing the shared truststore mount or `JAVA_TOOL_OPTIONS` |
| `No subject alternative names matching` | `EUREKA_HOSTNAME` does not match the certificate's DNS name |
| `curl: (2) no URL specified` | Shell variable (for example `$CA`) is empty. Use `--cacert certs/ca.crt` |