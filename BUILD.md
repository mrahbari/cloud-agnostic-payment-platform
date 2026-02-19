# Build Guide

This project supports both **Maven** and **Gradle** build tools. Choose whichever you prefer.

## Quick Start

### Maven
```bash
# Build and install all modules
mvn clean install

# Run Identity Service
mvn spring-boot:run -pl services/identity-service
```

### Gradle
```bash
# Build and install all modules
./gradlew clean build

# Run Identity Service
./gradlew :services:identity-service:bootRun
```

---

## Project Structure

```
payment-platform/
├── common/                          # Shared library (JAR)
├── services/
│   ├── identity-service/            # User management
│   ├── wallet-service/              # Wallet & balances
│   ├── payment-service/             # Payment processing
│   ├── ledger-service/              # Accounting
│   ├── risk-service/                # Fraud detection
│   └── notification-service/        # Notifications
├── pom.xml                          # Maven parent POM
├── build.gradle                     # Gradle root script
└── settings.gradle                  # Gradle settings
```

---

## Maven Commands

### Build Commands

```bash
# Clean and compile all modules
mvn clean compile

# Clean, compile, and run tests
mvn clean test

# Clean, compile, test, and package (JAR)
mvn clean package

# Clean and install to local repository
mvn clean install

# Build without running tests
mvn clean install -DskipTests

# Build with offline mode (use local cache)
mvn clean install -o
```

### Run Services

```bash
# Run Identity Service
mvn spring-boot:run -pl services/identity-service

# Run Wallet Service
mvn spring-boot:run -pl services/wallet-service

# Run Payment Service
mvn spring-boot:run -pl services/payment-service

# Run with specific profile
mvn spring-boot:run -pl services/identity-service -Dspring-boot.run.profiles=local
```

### Test Commands

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=IdentityServiceIntegrationTest -pl services/identity-service

# Run tests matching pattern
mvn test -Dtest="*Test" -pl services/identity-service

# Run integration tests (with profile)
mvn verify -Pintegration -pl services/identity-service

# Generate code coverage report
mvn jacoco:report -pl services/identity-service

# Open coverage report in browser
mvn jacoco:report -pl services/identity-service && open services/identity-service/target/site/jacoco/index.html
```

### Dependency Management

```bash
# Show dependency tree
mvn dependency:tree -pl services/identity-service

# Analyze dependencies
mvn dependency:analyze -pl services/identity-service

# List unused dependencies
mvn dependency:analyze-only -pl services/identity-service

# Update dependencies (requires versions-maven-plugin)
mvn versions:display-dependency-updates
```

### Module-Specific Builds

```bash
# Build only common module
mvn clean install -pl common

# Build specific service
mvn clean install -pl services/identity-service

# Build service with dependencies
mvn clean install -pl services/identity-service -am

# Build multiple modules
mvn clean install -pl common,services/identity-service,services/wallet-service

# Resume build from specific module
mvn clean install -rf :wallet-service
```

### Advanced Maven

```bash
# Debug build
mvn clean install -X

# Show deprecation warnings
mvn clean install -X -Ddeprecation=true

# Skip checkstyle and other quality checks
mvn clean install -Dcheckstyle.skip=true -Dspotbugs.skip=true

# Build with custom Maven repo
mvn clean install -Dmaven.repo.local=/path/to/repo
```

---

## Gradle Commands

### Build Commands

```bash
# Clean and compile all modules
./gradlew clean compileJava

# Clean, compile, and run tests
./gradlew clean test

# Clean, compile, test, and package (JAR)
./gradlew clean build

# Build without running tests
./gradlew clean build -x test

# Build with refresh dependencies
./gradlew clean build --refresh-dependencies

# Build with offline mode
./gradlew clean build --offline
```

### Run Services

```bash
# Run Identity Service
./gradlew :services:identity-service:bootRun

# Run Wallet Service
./gradlew :services:wallet-service:bootRun

# Run Payment Service
./gradlew :services:payment-service:bootRun

# Run with specific profile
./gradlew :services:identity-service:bootRun --args='--spring.profiles.active=local'
```

### Test Commands

```bash
# Run all tests
./gradlew test

# Run specific test class
./gradlew :services:identity-service:test --tests "IdentityServiceIntegrationTest"

# Run tests matching pattern
./gradlew :services:identity-service:test --tests "*Test"

# Run integration tests
./gradlew :services:identity-service:integrationTest

# Generate code coverage report
./gradlew :services:identity-service:jacocoTestReport

# Open coverage report
./gradlew :services:identity-service:jacocoTestReport && open services/identity-service/build/reports/jacoco/test/html/index.html
```

### Dependency Management

```bash
# Show dependency tree
./gradlew :services:identity-service:dependencies

# Show specific configuration
./gradlew :services:identity-service:dependencies --configuration runtimeClasspath

# Refresh dependencies
./gradlew :services:identity-service:dependencies --refresh-dependencies

# List outdated dependencies (requires plugin)
./gradlew dependencyUpdates
```

### Module-Specific Builds

```bash
# Build only common module
./gradlew :common:build

# Build specific service
./gradlew :services:identity-service:build

# Build with dependencies
./gradlew :services:identity-service:build --include-build common

# Build multiple modules
./gradlew :common:build :services:identity-service:build :services:wallet-service:build

# Dry-run (see what would be executed)
./gradlew :services:identity-service:build --dry-run
```

### Advanced Gradle

```bash
# Debug build
./gradlew clean build --debug

# Profile build performance
./gradlew clean build --profile

# Show build scan (requires plugin)
./gradlew clean build --scan

# Parallel build (faster for multi-module)
./gradlew clean build --parallel

# Configure on demand (faster configuration)
./gradlew clean build --configure-on-demand

# Build with custom Gradle home
./gradlew clean build -Dgradle.user.home=/path/to/gradle
```

---

## Build Comparison

| Task | Maven | Gradle |
|------|-------|--------|
| Clean build | `mvn clean install` | `./gradlew clean build` |
| Skip tests | `-DskipTests` | `-x test` |
| Run service | `mvn spring-boot:run -pl :service` | `./gradlew :service:bootRun` |
| Single module | `-pl services/name` | `:services:name:build` |
| With dependencies | `-pl X -am` | `:X:build` (auto-includes deps) |
| Coverage report | `mvn jacoco:report` | `./gradlew :module:jacocoTestReport` |
| Dependency tree | `mvn dependency:tree` | `./gradlew :module:dependencies` |
| Offline mode | `-o` | `--offline` |
| Refresh deps | N/A | `--refresh-dependencies` |
| Parallel build | `-T` (threads) | `--parallel` |
| Build profile | N/A | `--profile` |

---

## Troubleshooting

### Maven Issues

```bash
# Clear local repository cache
rm -rf ~/.m2/repository/com/payment
mvn clean install

# Force update snapshots
mvn clean install -U

# Increase Maven memory
export MAVEN_OPTS="-Xmx2g -XX:MaxMetaspaceSize=512m"
mvn clean install
```

### Gradle Issues

```bash
# Clear Gradle cache
./gradlew clean --refresh-dependencies

# Stop Gradle daemon
./gradlew --stop

# Increase Gradle memory (gradle.properties)
org.gradle.jvmargs=-Xmx2g -XX:MaxMetaspaceSize=512m

# Rebuild with daemon disabled
./gradlew clean build --no-daemon
```

### Common Issues

**Issue: Cannot find module**
```bash
# Maven: Ensure you're in the platform directory
cd platform
mvn clean install

# Gradle: Use full module path
./gradlew :services:identity-service:build
```

**Issue: Tests failing due to Docker**
```bash
# Ensure Docker is running
docker ps

# For Testcontainers, ensure Docker socket is accessible
ls -la /var/run/docker.sock
```

**Issue: Port already in use**
```bash
# Kill process on port 8081 (Identity Service)
lsof -ti:8081 | xargs kill -9

# Or change port in application.yml
server.port: 8091
```

---

## Performance Tips

### Maven
```bash
# Use Maven Daemon for faster builds
mvnd clean install

# Parallel builds (4 threads)
mvn clean install -T 4

# Only build changed modules (requires CiFriendly)
mvn clean install -pl :changed-module
```

### Gradle
```bash
# Enable build cache
./gradlew clean build --build-cache

# Use configuration on demand
./gradlew clean build --configure-on-demand

# Parallel execution
./gradlew clean build --parallel

# Combine for maximum speed
./gradlew clean build --parallel --configure-on-demand --build-cache
```

---

## CI/CD Integration

### GitHub Actions (Maven)
```yaml
- name: Build with Maven
  run: mvn clean verify -B
  working-directory: platform
```

### GitHub Actions (Gradle)
```yaml
- name: Build with Gradle
  run: ./gradlew clean build
  working-directory: platform
```

### Jenkins (Maven)
```groovy
stage('Build') {
    steps {
        dir('platform') {
            sh 'mvn clean verify'
        }
    }
}
```

### Jenkins (Gradle)
```groovy
stage('Build') {
    steps {
        dir('platform') {
            sh './gradlew clean build'
        }
    }
}
```
