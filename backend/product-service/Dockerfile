FROM eclipse-temurin:21-jdk

WORKDIR /app

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

RUN chmod +x mvnw && ./mvnw dependency:go-offline

COPY src/ src/

RUN ./mvnw package -DskipTests

EXPOSE 6060

ENTRYPOINT ["java", "-jar", "target/product-service-0.0.1-SNAPSHOT.jar"]