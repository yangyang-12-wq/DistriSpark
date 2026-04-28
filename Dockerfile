FROM maven:3.9.9-eclipse-temurin-17 AS builder

ARG MODULE=product-service

WORKDIR /app

COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
COPY common/pom.xml common/pom.xml
COPY user-service/pom.xml user-service/pom.xml
COPY gateway-service/pom.xml gateway-service/pom.xml
COPY product-service/pom.xml product-service/pom.xml
COPY inventory-service/pom.xml inventory-service/pom.xml
COPY order-service/pom.xml order-service/pom.xml
COPY payment-service/pom.xml payment-service/pom.xml

RUN chmod +x mvnw

COPY common/src common/src
COPY user-service/src user-service/src
COPY gateway-service/src gateway-service/src
COPY product-service/src product-service/src
COPY inventory-service/src inventory-service/src
COPY order-service/src order-service/src
COPY payment-service/src payment-service/src

RUN ./mvnw -pl ${MODULE} -am clean package -DskipTests

FROM eclipse-temurin:17-jre

ARG MODULE=product-service

WORKDIR /app

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

COPY --from=builder /app/${MODULE}/target/${MODULE}-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java ${JAVA_OPTS} -jar /app/app.jar"]
