# Getepay Payment Gateway Service

![Java](https://img.shields.io/badge/Java-17-blue.svg)  
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.18-green.svg)  
![Maven](https://img.shields.io/badge/Maven-3.6+-yellow.svg)  
![License](https://img.shields.io/badge/License-Private-red.svg)

A Spring Boot payment gateway service that creates payment links, processes refunds, logs API activity, and supports retry schedulers and webhooks.

---

## 📋 Table of Contents
- [Features](#features)
- [Prerequisites](#prerequisites)
- [Quick Start](#quick-start)
- [Configuration](#configuration)
    - [.sample_env (example)](#sampleproperties-example)
    - [Feature flags](#feature-flags)
    - [Security recommendations & .gitignore](#security-recommendations--gitignore)
- [API Endpoints (cURL examples)](#api-endpoints-curl-examples)
- [Development & Project Layout](#development--project-layout)
- [Testing](#testing)
    - [Unit tests vs Integration tests](#unit-tests-vs-integration-tests)
    - [Coverage (JaCoCo)](#coverage-jacoco)
- [Deployment](#deployment)
- [Database — Schema Summary](#database--schema-summary)
- [Troubleshooting & Best Practices](#troubleshooting--best-practices)
- [Support & Contributing](#support--contributing)
- [Application versioning](#application-versioning)

---

## ✨ Features
- AES/CBC/PKCS5 encryption for sensitive payloads
- Dual invoice/payment flows (primary + v2)
- Retry schedulers (Quartz) for payments, refunds and webhooks (toggleable)
- Refund processing + reconciliation
- Webhook delivery tracking and retry logging
- Health checks and basic metrics endpoints (`/_health/pulse`)
- DB setup (in `src/main/db_scripts/`)
- API request/response audit logging

---

## 🔧 Prerequisites
- **Java**: JDK 17
- **Maven**: 3.6+
- **MySQL**: 5.7+
- **Network**: outbound connectivity to payment gateway endpoints

**System requirements — why these values?**
- **512MB RAM (minimum)**: Enough for a lightweight dev run without many concurrent threads.
- **~2GB RAM (recommended for production)**: Recommended when using connection pools, Quartz schedulers, Flyway DB migrations, and to handle bursts of parallel requests under expected load.
- **~16GB disk**: For the application JAR, logs, and migrations — actual disk needs will grow with log retention and DB size.

These are baseline estimates; always adjust according to your environment and load.

---

## 🚀 Quick Start

### 1. Clone & verify
```bash
git clone <repository-url>
cd getepay-service
```
- Verify Java and Maven
    ```bash
    java -version
    mvn -version
    ```

### 2. Database Setup
```sql
-- Create production DB (example)
CREATE DATABASE getepay_ms CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER 'appuser'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON getepay_ms.* TO 'appuser'@'localhost';
FLUSH PRIVILEGES;
```

---

## ⚙️ Configuration

- Copy the template .sample_env from the repository to a private .env file (or create a secrets file in /etc/getepay/env), and fill in real values. Example:
    ```bash
      cp .env.sample .env
      # edit .env and add your real credentials, then make it readable only by the service user
      chmod 600 .env
  ```
- The application reads secrets from environment variables (preferred) or an external EnvironmentFile. Use one of these approaches at runtime:
  ```
  1. Local / ad-hoc: export $(grep -v '^#' .env | xargs) then run java -jar ... or mvn spring-boot:run. 
  2. systemd (production): create /etc/getepay/env with the same variables, and point EnvironmentFile=/etc/getepay/env in the unit file (example below).
  ```
- This keeps the repository free of secrets; .sample_env is a template that explains what values to set.
- .sample_env is a template and ships in the repo. Copy it to .env and replace placeholder values with production credentials. .env must not be committed — add it to .gitignore.

### Where to store secrets
- Keep secrets outside the repository. Recommended options:
    - Environment file (recommended for VMs & simple deployments)
      Create a private .env (based on .sample_env) on the host machine and make it readable only by the service user:
       ```bash
        cp .env.sample /opt/getepay/.env
        sudo chown getepay_user:getepay_user /opt/getepay/.env
        sudo chmod 600 /opt/getepay/.env
       ```
    - Load it into the environment before starting the app (one-liner):
        ```bash
        export $(grep -v '^#' /opt/getepay/.env | xargs)
        java -jar target/getepay-webservice-1.0.0.jar
       ```
    - Create /etc/getepay/env with KEY=VALUE pairs and reference it in the systemd unit with EnvironmentFile=/etc/getepay/env. This keeps secrets outside the repo and controlled by the OS.
  

### Feature Flags (BackJobs)
Stored in `application.yml` file — used to toggle background jobs (0 - inactive; 1 - active):
- `payment-retry-enabled` — 0/1 — payment retry scheduler
- `refund-recon-enabled` — 0/1 — refund reconciliation job
- `webhook-retry-enabled` — 0/1 — webhook retry scheduler

> **Recommendation:** Seed safe defaults (e.g., all zeros) in `db_scripts/02_seed/01_insert_reference_data.sql`. Environment-specific values can be changed by DB scripts or migration steps during deployment.

---

## 3. Build and Run

### Build:

- Build with tests (recommended)
  ```bash
  mvn clean package
  ```
- Skip tests — only for local debugging or CI fast iteration. Do not use in production release pipelines.
  ```bash
  mvn clean package -DskipTests
  ```

**Run:**

- Setup environment variables using `export ENV_VAR=value` or load from an external .env file using:
    ```bash
        export $(grep -v '^#' /tmp/.env | xargs)
    ```
  **NOTE:** use `./.env.sample` as a template to setup your environment variables. Do not commit real secrets to Git.
- For Development:
   ```bash
    mvn spring-boot:run -Dspring-boot.run.profiles=dev
   ```
- For Production:
  ```bash
    java -jar target/getepay-webservice-1.0.0.jar
  ```

Default base URL: `http://localhost:8081`

---

## 📡 API Endpoints

### Health Check
```http
GET /_health/pulse
```
We use a single canonical health endpoint: `/_health/pulse`.

### Payment Processing
```http
POST /pay
Content-Type: application/json
```
**Request Body:**
```json
{
  "amount": 105.00,
  "ekoTrxnid": "1232413212",
  "description": "Test payment",
  "userName": "Test User",
  "userCode": "TEST123",
  "mobileNumber": "9999999999",
  "returnUrl": "http://127.0.0.1:8000/success_payment"
}
```

**Success Response:**
```json
{
  "status": "SUCCESS",
  "message": "Payment link successfully created.",
  "mid": "108",
  "terminalId": "Getepay.merchant61062@icici",
  "response": {
    "paymentId": "generated_id",
    "paymentUrl": "https://payment.url",
    "qr": "base64_qr_code",
    "token": "payment_token"
  }
}
```

### Refund Processing
```http
POST /refund
Content-Type: application/json
```
**Request Body:**
```json
{
  "ekoTrxnid":"123241320",
  "referenceID":"574965917",
  "amount":105.00,
  "description":"Refund for 123241318"
}
```

### Transaction Status Query
```http
POST /requery/pending
Content-Type: application/json
```

### Additional Endpoints
- `POST /refund/common` — Alternative refund processing
- `POST /callback/payment` — Payment gateway callbacks (internal)

For full API documentation, see `./docs/api-specification.md`.

---

## 🛠️ Development

### Project Structure (short comment for each folder)
```
src/main/java/in/getepay/
├── Application.java        # Spring Boot entrypoint
├── config/                 # Spring @Configuration classes (DB, security, beans)
├── controller/             # REST controllers (HTTP layer)
├── service/                # Business logic services
├── repository/             # Spring Data JPA repositories (DB access)
├── model/                  # JPA entity models
├── dto/                    # Request / Response DTOs
├── scheduler/              # Quartz job definitions and schedulers
└── util/                   # Utilities (encryption, common helpers, logging)
```

### Running in Development
- Development profile
  ```bash
  mvn spring-boot:run -Dspring-boot.run.profiles=dev
  ```
- Debug with remote debugger on port 5005
  ```bash
  mvn spring-boot:run -Dspring-boot.run.jvmArguments="-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5005"
  ```

### Code Quality
- Run unit tests
  ```bash
  mvn test
  ```
- Run coverage report
- Open target/site/jacoco/index.html
  ```bash
  mvn clean test jacoco:report
  ```
---

## 🧪 Testing

### Unit Tests (what does "controllers in isolation" mean?)
- Unit tests should use `@WebMvcTest` + `MockMvc` to load **only controller-related beans**, not the full Spring application context. This avoids starting DB connections, schedulers, or external services, making tests faster and more focused.
- Use `@MockBean` to provide mocked service implementations that return the expected DTOs.
- Example test class: `PayControllerUnitTest` uses MockMvc to assert controller behavior without a DB.

### Integration Tests
- Use `@SpringBootTest` to load the full application context and wire up an in-memory DB (H2) or Testcontainers for real DB behavior.
- Integration tests are heavier and typically run under `mvn verify`.

### Running tests
- Run all unit tests
  ```bash
  mvn test
  ```
- Run a specific test class
  ```bash
  mvn test -Dtest=PayServiceTest
  ```
- Run integration tests (failsafe)
  ```bash
  mvn verify
  ```

---

## Coverage (JaCoCo)

- Inspect target/site/jacoco/index.html
  ```bash
  mvn clean test jacoco:report
  ```

---

## 🚢 Deployment

### Production Build
  ```bash
  mvn clean package -Pprod
  ```

**Configuration checklist:**
- Set production DB credentials (in .env)
- Configure AES keys (256-bit) and IVs (use secure random IVs per request if applicable)
- Update external payment gateway URLs and timeouts
- Set scheduler feature flags in `appilcation.yml`
- Configure logging levels and retention
- Secure actuator endpoints and monitoring

---

## 📄 Database Schema

### Core Tables
- **payments**: Transaction records
- **api_logs**: API request/response logs
- **response_codes**: Standard response code mappings

### Quartz Tables
- **QRTZ_***: Quartz scheduler tables for job management

---

## 🔧 Troubleshooting & Best Practices

**Common Issues**

#### Database Connection Fails
- Verify database is running and accessible
- Check credentials in `.env` (not in repo)
- Ensure database exists and user has proper privileges

#### Scheduler Not Running
- Check feature flags in `appication.yml` table
- Verify Quartz configuration and DB connectivity for QRTZ tables
- Inspect logs for scheduler errors

#### Encryption Errors
- Verify AES key and IV configuration
- Check request format and hex/base64 encoding expectations
- Validate encryption key length (256-bit) and correct cipher params

**Logs & Monitoring**
- Application logs: check console or configured log files
- Health endpoint: `http://<host>:<port>/_health/pulse`

**Best Practices**
- Do not commit secrets to Git — use `.gitignore` and secret managers
- Use structured logging and limited retention for logs
- Prefer `@WebMvcTest` for controller unit tests and `@SpringBootTest` for integration tests

---

## ✅ Review comments addressed in this README
- **Skipping tests**: clarified why `-DskipTests` exists and recommended not to use it for production builds
- **Unit tests isolation**: explained `@WebMvcTest` vs `@SpringBootTest` and what "not start full Spring context or DB" means
- **Secrets handling**: explicit instructions to use external `.env`, environment variables, or secret managers and add them to `.gitignore`
- **Health endpoints**: unified and canonicalized to `/_health/pulse`; legacy paths mapped internally if needed
- **System requirements**: clarified where 512MB / 2GB / 100MB come from
- **DB seed defaults**: recommended seeding safe defaults for feature flags and documented which values should not be seeded into the repo
- **Folder comments**: short purpose comments added for each folder

---

## Support & Contributing
- Follow the coding standards in `AGENTS.md`
- Write tests for new features
- Update documentation when adding features
- Submit pull requests for review and include unit/integration tests where applicable

---

## Application versioning
- Use semantic versioning for releases: `MAJOR.MINOR.PATCH` (e.g. `1.2.3`)
- Update the version in version.properties before each release.
    - revision=1.2.3
- Ensure pom.xml uses ${revision} in <version> and <finalName>.
- Build without tests:
  ```bash
      mvn clean package -DskipTests
  ```
- Check the version picked up from version.properties:
  ```bash
    mvn help:evaluate -Dexpression=project.version -q -DforceStdout
  ```
- Maintain a CHANGELOG.md for all public API changes.
- Commit, tag, and push releases:
  ```bash
    git add version.properties CHANGELOG.md
    git commit -m "chore(release): 1.2.3"
    git tag v1.2.3
    git push && git push --tags
  ```
