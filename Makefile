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

start-media:
	set -a; . ./.env; set +a; \
	export PRODUCT_KEYSTORE_PATH="$$(pwd)/$$PRODUCT_KEYSTORE_PATH"; \
	cd backend/media-service && ./mvnw spring-boot:run