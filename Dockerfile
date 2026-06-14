# ── Stage 1: Build ────────────────────────────────────────────────────────
FROM maven:3.9.6-eclipse-temurin-17 AS builder

WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -q

COPY src ./src
RUN mvn clean package -DskipTests -q

# ── Stage 2: Run ───────────────────────────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

RUN addgroup -S payment && adduser -S payment -G payment

COPY --from=builder /app/target/payment-service-0.0.1-SNAPSHOT.jar app.jar

RUN chown payment:payment app.jar
USER payment

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]