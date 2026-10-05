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
	(cd backend/product-service && ./mvnw spring-boot:run)	