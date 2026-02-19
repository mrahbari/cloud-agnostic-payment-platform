# Cloud Agnostic Payment Platform

## Overview

A production-grade, financial-grade microservices platform for payment processing, designed for scale (100k+ TPS) and high availability.

This platform now supports **pluggable cloud adapters** enabling seamless deployment across:
- **AWS** (Amazon Web Services)
- **GCP** (Google Cloud Platform)
- **Azure** (Microsoft Azure)
- **Local** (Development environment)

Switching between cloud providers is achieved through **Spring Profiles** without modifying any application code.

## Cloud Adapters Architecture

```
┌─────────────────────────────────────────────────────────┐
│                  Application Layer                       │
│  (Domain + Application Services - Cloud Agnostic)        │
└─────────────────────────────────────────────────────────┘
                          │
        ┌─────────────────┼─────────────────┐
        │                 │                 │
        ▼                 ▼                 ▼
┌───────────────┐ ┌───────────────┐ ┌───────────────┐
│ SecretsPort   │ │ MessagingPort │ │  CachePort    │
│ Observability │ │               │ │               │
└───────┬───────┘ └───────┬───────┘ └───────┬───────┘
        │                 │                 │
        └─────────────────┼─────────────────┘
                          │
        ┌─────────────────┴─────────────────┐
        │                 │                 │
        ▼                 ▼                 ▼
┌───────────────┐ ┌───────────────┐ ┌───────────────┐
│ AWS Adapter   │ │  GCP Adapter  │ │ Azure Adapter │
│   (aws)       │ │    (gcp)      │ │    (azure)    │
└───────────────┘ └───────────────┘ └───────────────┘
                          │
                          ▼
                  ┌───────────────┐
                  │ Local Adapter │
                  │    (local)    │
                  └───────────────┘
```

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                           API Gateway / Ingress                              │
│                         (AWS ALB / NGINX Ingress)                           │
└─────────────────────────────────────────────────────────────────────────────┘
                                      │
                                      ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                            Kubernetes Cluster                                │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐   │
│  │   Identity   │  │    Wallet    │  │   Payment    │  │    Ledger    │   │
│  │   Service    │  │   Service    │  │   Service    │  │   Service    │   │
│  │   (8081)     │  │   (8082)     │  │   (8083)     │  │   (8084)     │   │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘   │
│         │                 │                 │                 │            │
│         └─────────────────┴────────┬────────┴─────────────────┘            │
│                                    │                                        │
│                          ┌─────────▼─────────┐                             │
│                          │   Apache Kafka    │                             │
│                          │   (Event Backbone)│                             │
│                          └─────────┬─────────┘                             │
│                                    │                                        │
│         ┌──────────────────────────┼──────────────────────────┐            │
│         │                          │                          │            │
│  ┌──────▼───────┐          ┌───────▼───────┐         ┌───────▼───────┐    │
│  │    Risk      │          │ Notification  │         │   Common      │    │
│  │   Service    │          │   Service     │         │   Library     │    │
│  │   (8085)     │          │   (8086)      │         │               │    │
│  └──────┬───────┘          └───────────────┘         └───────────────┘    │
│         │                                                                │
└─────────┼────────────────────────────────────────────────────────────────┘
          │
          ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                          AWS Infrastructure                                  │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐   │
│  │  Amazon RDS  │  │ ElastiCache  │  │ Amazon MSK   │  │   Secrets    │   │
│  │  (PostgreSQL)│  │   (Redis)    │  │   (Kafka)    │  │   Manager    │   │
│  └──────────────┘  └──────────────┘  └──────────────┘  └──────────────┘   │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐                     │
│  │  CloudWatch  │  │   Amazon     │  │   Amazon     │                     │
│  │   Metrics    │  │     SQS      │  │     SNS      │                     │
│  └──────────────┘  └──────────────┘  └──────────────┘                     │
└─────────────────────────────────────────────────────────────────────────────┘
```

## Microservices

### 1. Identity Service (Port 8081)
**Responsibilities:**
- User registration and authentication
- JWT token management
- KYC verification levels
- Account status management

**Key Features:**
- BCrypt password hashing (cost factor 12)
- Role-based access control (RBAC)
- Email verification workflow
- KYC levels: NONE, BASIC, INTERMEDIATE, ADVANCED

**API Endpoints:**
```
POST   /api/v1/users/register          - Register new user
POST   /api/v1/users/authenticate      - Authenticate and get JWT token
GET    /api/v1/users/{userId}          - Get user by ID
GET    /api/v1/users/email/{email}     - Get user by email
POST   /api/v1/users/{userId}/kyc/verify - Verify KYC level
POST   /api/v1/users/{userId}/suspend  - Suspend user account
POST   /api/v1/users/{userId}/activate - Activate user account
```

### 2. Wallet Service (Port 8082)
**Responsibilities:**
- Wallet creation and management
- Balance tracking (available, pending, total)
- Transaction history
- Fund holds for payment authorization

**Key Features:**
- Multi-currency support (USD, EUR, GBP, CAD, AUD, JPY, CHF)
- Optimistic locking for concurrent updates
- Idempotent credit/debit operations
- Double-entry bookkeeping integration

**API Endpoints:**
```
POST   /api/v1/wallets                  - Create wallet
GET    /api/v1/wallets/user/{userId}    - Get wallet by user
POST   /api/v1/wallets/{walletId}/credit  - Credit funds
POST   /api/v1/wallets/{walletId}/debit   - Debit funds
GET    /api/v1/wallets/{walletId}/transactions - Transaction history
```

### 3. Payment Service (Port 8083)
**Responsibilities:**
- Payment authorization and capture
- Refund processing
- Settlement batch processing
- Payment lifecycle management

**Key Features:**
- Saga pattern for distributed transactions
- Outbox pattern for event consistency
- Idempotency key support
- Payment states: PENDING → AUTHORIZED → CAPTURED → REFUNDED

**API Endpoints:**
```
POST   /api/v1/payments                 - Create payment
POST   /api/v1/payments/{id}/authorize  - Authorize payment
POST   /api/v1/payments/{id}/capture    - Capture authorized payment
POST   /api/v1/payments/{id}/refund     - Refund payment
GET    /api/v1/payments/{id}            - Get payment details
```

### 4. Ledger Service (Port 8084)
**Responsibilities:**
- Double-entry accounting
- Chart of accounts management
- Journal entry creation
- Financial reporting

**Key Features:**
- Immutable audit trail
- Balanced journal entries (debits = credits)
- Account types: ASSET, LIABILITY, EQUITY, REVENUE, EXPENSE

### 5. Risk/Fraud Service (Port 8085)
**Responsibilities:**
- Real-time fraud detection
- Risk scoring
- Rule engine
- Velocity checks

**Key Features:**
- Configurable fraud rules
- Device fingerprinting
- Blacklist management
- Transaction velocity tracking

### 6. Notification Service (Port 8086)
**Responsibilities:**
- Email notifications
- Webhook delivery
- Event-driven notifications

**Key Features:**
- Async processing via Kafka
- Retry with exponential backoff
- Dead letter queue for failed notifications

## Technology Stack

### Core Technologies
- **Language:** Java 17
- **Framework:** Spring Boot 3.2.1
- **Build Tools:** Maven 3.9+ AND Gradle 8.5 (both supported)
- **Database:** PostgreSQL 15
- **Cache:** Redis 7
- **Message Broker:** Apache Kafka 3.6

### AWS Services
- **Compute:** EKS (Kubernetes)
- **Database:** RDS for PostgreSQL / Aurora
- **Cache:** ElastiCache for Redis
- **Messaging:** MSK (Managed Kafka)
- **Secrets:** AWS Secrets Manager
- **Monitoring:** CloudWatch
- **Queue:** SQS (for async notifications)
- **Pub/Sub:** SNS

### Security
- JWT authentication with HS256
- BCrypt password hashing
- TLS 1.3 enforcement
- Input validation and sanitization
- Replay attack protection via idempotency keys

### Observability
- Spring Boot Actuator
- Micrometer metrics
- Prometheus scraping
- Structured JSON logging
- Distributed tracing with correlation IDs

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.9+
- Docker & Docker Compose
- Kubernetes (for production deployment)

### Local Development with Docker Compose

```bash
cd platform/docker

# Start all services
docker-compose up -d

# View logs
docker-compose logs -f identity-service

# Stop all services
docker-compose down
```

### Building the Project

#### Using Maven
```bash
# Build all modules
mvn clean install

# Build without tests
mvn clean install -DskipTests

# Build specific service
mvn clean install -pl services/identity-service -am

# Run specific service
mvn spring-boot:run -pl services/identity-service
```

#### Using Gradle
```bash
# Build all modules
./gradlew clean build

# Build without tests
./gradlew clean build -x test

# Build specific service
./gradlew :services:identity-service:build

# Run specific service
./gradlew :services:identity-service:bootRun
```

### Running Tests

#### Using Maven
```bash
# Run all tests
mvn test

# Run integration tests
mvn verify -Pintegration

# Run with code coverage
mvn verify -Pcoverage
```

#### Using Gradle
```bash
# Run all tests
./gradlew test

# Run integration tests
./gradlew integrationTest

# Run with code coverage
./gradlew jacocoTestReport
```

### Access Services

| Service | Port | URL |
|---------|------|-----|
| Identity | 8081 | http://localhost:8081 |
| Wallet | 8082 | http://localhost:8082 |
| Payment | 8083 | http://localhost:8083 |
| Ledger | 8084 | http://localhost:8084 |
| Risk | 8085 | http://localhost:8085 |
| Notification | 8086 | http://localhost:8086 |
| Kafka UI | 8090 | http://localhost:8090 |

### Health Check Endpoints
```bash
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
curl http://localhost:8083/actuator/health
```

## Payment Flow Example

### 1. User Registration
```bash
curl -X POST http://localhost:8081/api/v1/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "SecurePass123!",
    "firstName": "John",
    "lastName": "Doe"
  }'
```

### 2. Authentication
```bash
curl -X POST http://localhost:8081/api/v1/users/authenticate \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "SecurePass123!"
  }'
```

### 3. Create Wallet
```bash
curl -X POST "http://localhost:8082/api/v1/wallets?userId={userId}&currency=USD" \
  -H "Authorization: Bearer {token}"
```

### 4. Credit Wallet (Deposit)
```bash
curl -X POST http://localhost:8082/api/v1/wallets/{walletId}/credit \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 1000.00,
    "idempotencyKey": "unique-key-123",
    "description": "Initial deposit"
  }'
```

### 5. Create Payment
```bash
curl -X POST http://localhost:8083/api/v1/payments \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "payerId": "{payerId}",
    "recipientId": "{recipientId}",
    "amount": 100.00,
    "currency": "USD",
    "description": "Payment for services"
  }'
```

## Event-Driven Architecture

### Kafka Topics

| Topic | Partitions | Replication | Purpose |
|-------|------------|-------------|---------|
| user.events | 6 | 3 | User lifecycle events |
| wallet.events | 12 | 3 | Wallet balance changes |
| payment.events | 12 | 3 | Payment lifecycle events |
| payment.created | 12 | 3 | New payment notifications |
| payment.authorized | 12 | 3 | Authorization confirmations |
| payment.captured | 12 | 3 | Capture notifications |
| payment.failed | 12 | 3 | Payment failure events |
| fraud.events | 6 | 3 | Fraud detection alerts |
| notification.events | 6 | 3 | Notification requests |
| payment.dlq | 3 | 3 | Dead letter queue |

### Event Schema
All events follow CloudEvents specification:
```json
{
  "eventId": "uuid",
  "eventType": "PAYMENT_CREATED",
  "aggregateId": "payment-uuid",
  "aggregateType": "Payment",
  "occurredAt": "2024-01-15T10:30:00Z",
  "sourceService": "payment-service",
  "correlationId": "trace-uuid",
  "schemaVersion": 1,
  "data": { ... }
}
```

## Database Schema

### Key Tables

**users** - User accounts
- Optimistic locking via `version` column
- KYC tracking with `kyc_level`
- Status: PENDING_VERIFICATION, ACTIVE, SUSPENDED, CLOSED

**wallets** - User wallets
- Multi-currency support
- Balance tracking: `balance`, `available_balance`, `pending_balance`
- Unique constraint on (user_id, currency)

**payments** - Payment transactions
- Full lifecycle tracking
- Idempotency key support
- Risk score integration

**journal_entries / journal_entry_lines** - Double-entry accounting
- Immutable audit trail
- Balanced entries enforced by trigger

## Resilience Patterns

### Circuit Breaker (Resilience4j)
```yaml
resilience4j.circuitbreaker.instances.default:
  slidingWindowSize: 10
  failureRateThreshold: 50
  waitDurationInOpenState: 5s
  automaticTransitionFromOpenToHalfOpenEnabled: true
```

### Retry Policy
```yaml
resilience4j.retry.instances.default:
  maxAttempts: 3
  waitDuration: 1s
  exponentialBackoffMultiplier: 2
```

### Rate Limiting
```yaml
resilience4j.ratelimiter.instances.default:
  limitForPeriod: 100
  limitRefreshPeriod: 1s
```

## Scaling Strategy

### Horizontal Scaling
- Stateless services scale via Kubernetes HPA
- CPU threshold: 70%
- Memory threshold: 80%
- Min replicas: 3, Max replicas: 20

### Database Scaling
- Read replicas for read-heavy workloads
- Connection pooling via HikariCP (max 20 connections)
- Partitioning for high-volume tables

### Kafka Scaling
- Multiple partitions for parallel processing
- Consumer groups for load distribution
- Exactly-once semantics enabled

## Security Considerations

### Authentication Flow
1. User registers → credentials stored with BCrypt hash
2. User authenticates → JWT token issued (24h expiry)
3. Token included in Authorization header: `Bearer <token>`
4. Token validated on each request

### Idempotency
- All mutating operations support idempotency keys
- Keys stored in Redis with 24h TTL
- Duplicate requests return cached response

### Data Protection
- TLS 1.3 for all communications
- Secrets managed via AWS Secrets Manager
- No sensitive data in logs
- PII encryption at rest

## Monitoring & Alerting

### Key Metrics
- **JVM:** Heap usage, GC pauses, thread count
- **HTTP:** Request rate, latency (p50, p95, p99), error rate
- **Database:** Connection pool usage, query latency
- **Kafka:** Consumer lag, produce rate
- **Business:** Payment volume, success rate, fraud rate

### CloudWatch Alarms
- CPU utilization > 80% for 5 minutes
- Memory utilization > 85% for 5 minutes
- Error rate > 1% for 5 minutes
- Kafka consumer lag > 10000 messages

## Deployment

### Kubernetes Deployment
```bash
# Apply namespace and configurations
kubectl apply -f k8s/deployment.yaml

# Check deployment status
kubectl get deployments -n payment-platform

# Scale services
kubectl scale deployment payment-service --replicas=10 -n payment-platform
```

### AWS Architecture
- **EKS:** Kubernetes cluster across 3 AZs
- **RDS:** Multi-AZ PostgreSQL with read replica
- **ElastiCache:** Redis cluster with 2 nodes
- **MSK:** 3-broker Kafka cluster
- **ALB:** Application Load Balancer with WAF
- **CloudWatch:** Centralized logging and monitoring

## Cost Considerations (AWS)

### Estimated Monthly Costs (Production)
| Service | Configuration | Estimated Cost |
|---------|--------------|----------------|
| EKS | 5 nodes (m5.xlarge) | $900 |
| RDS | db.r5.xlarge, Multi-AZ | $600 |
| ElastiCache | cache.r5.large, 2 nodes | $300 |
| MSK | kafka.m5.large, 3 brokers | $450 |
| ALB | Application Load Balancer | $25 |
| CloudWatch | Logs + Metrics | $100 |
| **Total** | | ~$2,375/month |

### Cost Optimization
- Use Spot instances for stateless services
- Reserved Instances for databases
- Auto-scaling based on demand
- Log retention policies

## Failure Scenarios

### Database Failure
- Automatic failover to standby (RDS Multi-AZ)
- Circuit breaker opens to prevent cascade
- Retry with exponential backoff

### Kafka Outage
- Producers buffer messages locally
- Retry with backoff
- Dead letter queue for undeliverable messages

### Service Failure
- Kubernetes restarts failed pods
- HPA scales up replacement instances
- Circuit breaker prevents overload

## Testing

### Run Tests

#### Maven
```bash
# Unit tests
mvn test

# Integration tests with Testcontainers
mvn verify -Pintegration

# Code coverage
mvn verify -Pcoverage
```

#### Gradle
```bash
# Unit tests
./gradlew test

# Integration tests with Testcontainers
./gradlew integrationTest

# Code coverage
./gradlew jacocoTestReport
```

### Test Categories
- **Unit Tests:** JUnit 5, Mockito
- **Integration Tests:** Testcontainers (PostgreSQL, Kafka)
- **Contract Tests:** Spring Cloud Contract
- **Concurrency Tests:** @RepeatedTest with thread pools

## Tradeoffs & Decisions

### Why PostgreSQL?
- ACID compliance for financial data
- JSONB for flexible metadata
- Strong consistency guarantees
- **Risk:** Write scaling requires sharding strategy

### Why Kafka?
- High throughput (millions of messages/sec)
- Durability with replication
- Event sourcing support
- **Risk:** Operational complexity, requires dedicated team

### Why Redis?
- Sub-millisecond latency for idempotency checks
- Atomic operations for distributed locks
- **Risk:** Data loss on failure (mitigated with AOF)

### Why Saga Pattern?
- Avoids distributed transactions (2PC)
- Better performance and availability
- **Risk:** Eventual consistency, complex rollback logic

## Future Enhancements

1. **Multi-tenancy:** Support multiple organizations
2. **Internationalization:** Additional currencies and languages
3. **Real-time Analytics:** Apache Flink for stream processing
4. **Machine Learning:** Enhanced fraud detection models
5. **GraphQL API:** Alternative to REST for complex queries

## Contributing

1. Follow SOLID principles
2. Maintain test coverage > 80%
3. Document all public APIs
4. Use conventional commits
5. Run `mvn verify` before PR

## Support

For production support, contact the platform team via the internal Slack channel.

---

## Quick Start Guide

### 1. Prerequisites
```bash
# Required
Java 17+
Maven 3.9+ OR Gradle 8.5+
Docker & Docker Compose
Git

# Optional (for development)
IntelliJ IDEA / Eclipse
Postman / Insomnia
```

### 2. Clone and Build
```bash
git clone <repository-url>
cd platform

# Build with Maven
mvn clean install -DskipTests

# OR build with Gradle
./gradlew clean build -x test
```

### 3. Start Infrastructure
```bash
cd docker
docker-compose up -d postgres kafka redis
```

### 4. Start Services
```bash
# Start all services
docker-compose up -d

# OR start individual service
docker-compose up -d identity-service
```

### 5. Verify Health
```bash
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
curl http://localhost:8083/actuator/health
```

### 6. Test the API
```bash
# Register a user
curl -X POST http://localhost:8081/api/v1/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "SecurePass123!",
    "firstName": "John",
    "lastName": "Doe"
  }'

# Authenticate
curl -X POST http://localhost:8081/api/v1/users/authenticate \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "SecurePass123!"
  }'
```

---

## Environment Variables Reference

| Variable | Description | Default | Service |
|----------|-------------|---------|---------|
| `DB_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/<db>` | All |
| `DB_USERNAME` | Database username | `postgres` | All |
| `DB_PASSWORD` | Database password | `postgres` | All |
| `REDIS_HOST` | Redis hostname | `localhost` | All |
| `REDIS_PORT` | Redis port | `6379` | All |
| `REDIS_PASSWORD` | Redis password | (none) | All |
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka brokers | `localhost:9092` | All |
| `JWT_SECRET` | JWT signing secret | (development default) | All |
| `JWT_EXPIRATION_MS` | JWT token validity | `86400000` (24h) | All |
| `SPRING_PROFILES_ACTIVE` | Spring profile | `default` | All |
| `AWS_REGION` | AWS region | `us-east-1` | All |

---

## API Request/Response Examples

### Register User
**Request:**
```json
POST /api/v1/users/register
{
  "email": "john@example.com",
  "password": "SecurePass123!",
  "firstName": "John",
  "lastName": "Doe",
  "phoneNumber": "+1234567890"
}
```

**Response:**
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "email": "john@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "status": "PENDING_VERIFICATION",
    "kycLevel": "NONE",
    "createdAt": "2024-01-15T10:30:00Z"
  },
  "timestamp": "2024-01-15T10:30:00Z"
}
```

### Create Payment
**Request:**
```json
POST /api/v1/payments
Authorization: Bearer <token>
{
  "payerId": "550e8400-e29b-41d4-a716-446655440000",
  "recipientId": "660e8400-e29b-41d4-a716-446655440001",
  "amount": 100.00,
  "currency": "USD",
  "description": "Payment for services",
  "idempotencyKey": "unique-key-12345"
}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "paymentId": "770e8400-e29b-41d4-a716-446655440002",
    "status": "PENDING",
    "amount": 100.00,
    "currency": "USD"
  }
}
```

---

## Health Check Endpoints

| Endpoint | Description |
|----------|-------------|
| `/actuator/health` | Basic health check |
| `/actuator/health/liveness` | Liveness probe (K8s) |
| `/actuator/health/readiness` | Readiness probe (K8s) |
| `/actuator/info` | Application info |
| `/actuator/metrics` | Application metrics |
| `/actuator/prometheus` | Prometheus metrics endpoint |

---

## Troubleshooting

### Common Issues

**1. Port Already in Use**
```bash
# Check what's using the port
lsof -i :8081

# Kill the process
kill -9 $(lsof -t -i :8081)

# Or change port in application.yml
server.port: 8091
```

**2. Database Connection Failed**
```bash
# Check if PostgreSQL is running
docker-compose ps postgres

# View database logs
docker-compose logs postgres

# Verify connection
docker-compose exec postgres psql -U postgres -c "\l"
```

**3. Kafka Connection Issues**
```bash
# Check Kafka status
docker-compose ps kafka

# View Kafka logs
docker-compose logs kafka

# List topics
docker-compose exec kafka kafka-topics --bootstrap-server localhost:9092 --list
```

**4. Build Failures**
```bash
# Clean and rebuild
mvn clean install -U -DskipTests

# Or with Gradle
./gradlew clean build --refresh-dependencies -x test

# Check Java version
java -version  # Must be 17+
```

**5. Testcontainers Docker Issues**
```bash
# Ensure Docker is running
docker ps

# Check Docker socket permissions
ls -la /var/run/docker.sock

# For WSL2, ensure Docker Desktop is running
```

---

## Development Workflow

### 1. Create Feature Branch
```bash
git checkout -b feature/PAY-123-add-refund-api
```

### 2. Make Changes
- Follow existing code patterns
- Add unit tests for new code
- Update documentation if needed

### 3. Run Tests Locally
```bash
# Run all tests
mvn test

# Run specific test
mvn test -Dtest=PaymentServiceTest

# Check code style
mvn checkstyle:check
```

### 4. Commit Changes
```bash
git add .
git commit -m "feat: add refund API endpoint

- Implement refund creation
- Add refund validation
- Add unit tests

Closes PAY-123"
```

### 5. Create Pull Request
- Push to remote branch
- Create PR with description
- Request code review
- Address feedback
- Merge after approval

---

## Database Migration Guide

### Flyway Migrations

Migrations are located in `db/migrations/`:
```
V1_0__Create_Users_Table.sql
V2_0__Create_Wallets_Tables.sql
V3_0__Create_Payments_Tables.sql
V4_0__Create_Ledger_Tables.sql
V5_0__Create_Risk_Fraud_Tables.sql
```

### Migration Naming Convention
```
V<VERSION>__<Description>.sql
Example: V1_0__Create_Users_Table.sql
```

### Apply Migrations
```bash
# Migrations run automatically on startup

# To check migration status
docker-compose exec postgres psql -U postgres -d identity_db \
  -c "SELECT * FROM flyway_schema_history"
```

### Rollback Migration (if needed)
```bash
# Flyway Pro only - for community edition, create reverse migration
V6_0__Drop_Old_Column.sql
```

---

## Configuration Reference

### application.yml Structure
```yaml
server:
  port: 8081

spring:
  application:
    name: identity-service
  datasource:
    url: ${DB_URL}
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
  jpa:
    hibernate.ddl-auto: validate
  kafka:
    bootstrap-servers: ${KAFKA_BOOTSTRAP_SERVERS}

jwt:
  secret: ${JWT_SECRET}
  expiration-ms: 86400000

resilience4j:
  circuitbreaker:
    instances:
      default:
        slidingWindowSize: 10
        failureRateThreshold: 50
```

### Profile-Specific Configuration
```bash
# Development
application-dev.yml

# Testing
application-test.yml

# Production
application-prod.yml
```

---

## Performance Benchmarks

| Metric | Target | Current |
|--------|--------|---------|
| Peak TPS | 50,000 | TBD |
| P99 Latency | < 100ms | TBD |
| Availability | 99.99% | TBD |
| RTO | < 5 min | TBD |
| RPO | < 1 min | TBD |

*Run benchmarks with: `./scripts/benchmark.sh`*

---

## Security Checklist

- [ ] Change default JWT secret in production
- [ ] Enable TLS for all endpoints
- [ ] Rotate database credentials regularly
- [ ] Enable AWS Secrets Manager for sensitive data
- [ ] Configure CORS properly
- [ ] Enable rate limiting
- [ ] Set up WAF rules
- [ ] Enable audit logging
- [ ] Configure security groups
- [ ] Enable encryption at rest

---

## Architecture Decision Records (ADRs)

Key architectural decisions documented:

1. **ADR-001**: PostgreSQL for financial data
2. **ADR-002**: Kafka for event streaming
3. **ADR-003**: Saga pattern for distributed transactions
4. **ADR-004**: Redis for idempotency and caching
5. **ADR-005**: Double-entry accounting for ledger

See `docs/adr/` for detailed records.
