start-all:
	# to start MongoDB
	docker compose up -d
	(cd backend/discovery-service && ./mvnw spring-boot:run) &
	(cd backend/product-service && ./mvnw spring-boot:run) &

stop:
	docker compose down

start-mongo:
	docker compose up 
	
start-discovery:
	(cd backend/discovery-service && ./mvnw spring-boot:run)

start-product:
	set -a; . ./.env; set +a; \
	export PRODUCT_KEYSTORE_PATH="$$(pwd)/$$PRODUCT_KEYSTORE_PATH"; \
	cd backend/product-service && ./mvnw spring-boot:run

start-user:
	set -a; . ./.env; set +a; \
	export PRODUCT_KEYSTORE_PATH="$$(pwd)/$$PRODUCT_KEYSTORE_PATH"; \
	cd backend/user-service && ./mvnw spring-boot:run

# start-media:
# 	set -a; . ./.env; set +a; \
# 	export PRODUCT_KEYSTORE_PATH="$$(pwd)/$$PRODUCT_KEYSTORE_PATH"; \
# 	cd backend/media-service && ./mvnw spring-boot:run

start-media:
	set -a; . ./.env; set +a; \
	export BUY01_ROOT="$(CURDIR)"; \
	export JAVA_TOOL_OPTIONS="-Djavax.net.ssl.trustStore=$(CURDIR)/backend/media-service/certs/media-truststore.jks -Djavax.net.ssl.trustStorePassword=changeit"; \
	cd backend/media-service && ./mvnw spring-boot:run

force-build-media-service:
    docker compose build --no-cache media-service
	docker compose up -d --force-recreate media-service
