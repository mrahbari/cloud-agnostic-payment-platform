# Multi-stage Dockerfile for Java microservices
# Stage 1: Build
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /build

# Copy pom files first for better caching
COPY pom.xml .
COPY common/pom.xml common/
COPY services/identity-service/pom.xml services/identity-service/
COPY services/wallet-service/pom.xml services/wallet-service/
COPY services/payment-service/pom.xml services/payment-service/
COPY services/ledger-service/pom.xml services/ledger-service/
COPY services/risk-service/pom.xml services/risk-service/
COPY services/notification-service/pom.xml services/notification-service/

# Download dependencies
RUN mvn dependency:go-offline -B || true

# Copy source code
COPY common/src common/src
COPY services/identity-service/src services/identity-service/src
COPY services/wallet-service/src services/wallet-service/src
COPY services/payment-service/src services/payment-service/src
COPY services/ledger-service/src services/ledger-service/src
COPY services/risk-service/src services/risk-service/src
COPY services/notification-service/src services/notification-service/src
COPY db/migrations db/migrations

# Build the project
RUN mvn clean package -DskipTests -B

# Stage 2: Runtime
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Install utilities for health checks
RUN apk --no-cache add curl netcat-openbsd

# Create non-root user
RUN addgroup -g 1001 appgroup && \
    adduser -u 1001 -G appgroup -D appuser

# Copy built artifacts
ARG SERVICE_NAME
COPY --from=builder /build/services/${SERVICE_NAME}/target/*.jar app.jar

# Copy migrations
COPY --from=builder /build/db/migrations /app/db/migrations

# Set ownership
RUN chown -R appuser:appgroup /app

USER appuser

# Expose service port (will be overridden by docker-compose)
EXPOSE 8080

# JVM options for production
ENV JAVA_OPTS="-Xms512m -Xmx1g -XX:+UseG1GC -XX:MaxGCPauseMillis=200 -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/app/logs"

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
