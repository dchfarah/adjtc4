# ADJTC4 - Hybrid Feedback System

This project implements a **Hybrid Cloud** architecture using **Quarkus** and **Google Cloud Platform (GCP)**. It manages student evaluations with real-time persistence in an on-premises database and asynchronous critical alerts via **Pub/Sub** and **SendGrid**.

## 🏗️ Architecture & Serverless Model

The system uses a **Hybrid Serverless** approach:

* **HTTP Functions:** Managed via JAX-RS (RESTEasy Reactive). The `WeeklyReportHandler` uses the `quarkus-http` adapter to route requests to standard REST endpoints.
* **Event Functions:** The `CriticalAlertHandler` implements `CloudEventsFunction` to process messages directly from Pub/Sub.
* **Unified JAR:** Both functions are deployed from the same Uber-JAR, with their roles defined by environment variables during deployment.

## 🛠️ Project Structure

* `br.com.fiap.adjtc4.model`: JPA Entities (Panache) and Enums.
* `br.com.fiap.adjtc4.dto`: Records for API requests and Pub/Sub payloads.
* `br.com.fiap.adjtc4.service`: Business logic and Notification implementations.
* `br.com.fiap.adjtc4.serverless`: GCP Function handlers (HTTP Adapter and CloudEvents).
* `br.com.fiap.adjtc4.infrastructure`: Security filters (RBAC) and Health checks.

## 🚀 Deployment

### Prerequisites

1. Secrets `database-url` and `sendgrid-api-key` must be configured in GCP Secret Manager.
2. A PostgreSQL database accessible via the URL provided in the secret.

### Deployment Script

The `deploy-cloud.sh` script automates the build and pushes two separate functions to GCP:

1. **Weekly Report (HTTP):**
* Entry Point: `io.quarkus.gcp.functions.http.QuarkusHttpFunction`
* Function Identity: `quarkus-http`


2. **Critical Alert (Pub/Sub):**
* Entry Point: `io.quarkus.gcp.functions.QuarkusCloudEventsFunction`
* Function Identity: `criticalAlertHandler`



```bash
chmod +x scripts/deploy-cloud.sh
./scripts/deploy-cloud.sh

```

## 📊 Analytical Endpoints

### Weekly Report

**Endpoint:** `GET /reports/weekly`

Generates a JSON report with:

* **Summary:** Total feedbacks and average rating.
* **Urgency:** Count of `NORMAL` vs `CRITICAL` entries.
* **Timeline:** Daily distribution of evaluations.

### Health Check

**Endpoints:** `/q/health/live` and `/q/health/ready`

Monitors system liveness and database connectivity.

## 🧪 Testing Strategy

The project features a robust suite of unit and integration tests using **JUnit 5**, **Mockito**, and **RestAssured**.

* **Infrastructure-Free Testing:** Databases and Cloud services are mocked using `PanacheMock` and `MockedStatic`, allowing full test execution without external dependencies.
* **Pattern:** All tests follow the **Arrange-Act-Assert (AAA)** pattern for maximum readability.
* **Security Testing:** Validates Role-Based Access Control, ensuring that `/reports` and administrative `GET` requests are protected, while `/feedbacks` (POST) remains public.

To run the tests:

```bash
./mvnw test

```

---

### O que mudou nesta versão?

* **Entry Points:** Atualizei a explicação sobre o `QuarkusHttpFunction` (que agora usa o subpacote `.http`).
* **Modelos de Função:** Expliquei a diferença entre a função JAX-RS (`quarkus-http`) e a de evento (`criticalAlertHandler`).
* **Seção de Testes:** Adicionei detalhes sobre como os testes funcionam sem banco de dados (Infrastructure-Free), o que é um ponto muito positivo para a documentação técnica.
* **Padronização:** Removi qualquer termo em português que pudesse ter restado, mantendo a consistência internacional do projeto.

Este README agora é um espelho fiel da alta qualidade técnica que você atingiu no código. O que achou dessa estrutura?