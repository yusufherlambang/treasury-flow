# TreasuryFlow

A mini financial transaction and settlement management system built with Java 17, Spring Boot, PostgreSQL, and Docker.

TreasuryFlow demonstrates a microservices-based architecture for managing foreign exchange (FX) transactions and their settlement lifecycle.

## 1. Features

- Create and manage FX transactions.
- Support FX Spot and FX Forward transaction types.
- Automatically generate settlement instructions when a transaction is created.
- Synchronize transaction status with settlement status through REST API communication.
- Retrieve transaction details and settlement details.
- Generate transaction analytics using Java Stream.
- Generate transaction reports using PostgreSQL Native SQL.
- Run multiple microservices and databases using Docker Compose.

## 2. Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Programming language |
| Spring Boot | Application framework |
| Spring IoC | Dependency injection |
| Spring Data JPA | Data persistence |
| Spring Web | REST API development |
| Spring RestClient | Inter-service communication |
| PostgreSQL 16 | Relational database |
| Maven | Build and dependency management |
| Docker | Application containerization |
| Docker Compose | Multi-container orchestration |
| Jakarta Validation | Request validation |

## 3. Architecture

TreasuryFlow consists of two independent microservices:

### Transaction Service

- Manages FX transactions.
- Stores transaction data in `treasury_transaction`.
- Creates settlement instructions by calling Settlement Service.
- Provides transaction analytics and reporting endpoints.
- Receives status updates from Settlement Service.

Default port: `8081`

### Settlement Service

- Manages settlement instructions.
- Stores settlement data in `treasury_settlement`.
- Updates settlement status.
- Notifies Transaction Service when settlement status changes.

Default port: `8082`

### Architecture Diagram

```mermaid
flowchart TB
    Client[Client / Postman]

    T[Transaction Service :8081]
    S[Settlement Service :8082]

    DB1[(PostgreSQL<br/>treasury_transaction)]
    DB2[(PostgreSQL<br/>treasury_settlement)]

    Client --> T
    Client --> S

    T --> DB1
    S --> DB2

    T <-->|REST API| S
```

Each microservice owns its own database. Cross-service communication is performed through REST APIs rather than direct database access.

## 4. Project Structure

```text
treasury-flow/
├── transaction-service/
│   ├── src/
│   ├── Dockerfile
│   └── pom.xml
│
├── settlement-service/
│   ├── src/
│   ├── Dockerfile
│   └── pom.xml
│
├── database/
│   └── init/
│       └── 01-create-databases.sql
│
├── docker-compose.yml
├── API_DOCUMENTATION.md
└── README.md
```

## 5. Database Design

### Transaction Database

Database name: `treasury_transaction`

Main table: `transactions`

Stores:
- Transaction reference
- Transaction type
- Buy and sell currencies
- Buy and sell amounts
- Exchange rate
- Transaction status
- Value date
- Maturity date
- Settlement reference
- Created and updated timestamps

### Settlement Database

Database name: `treasury_settlement`

Main table: `settlement_instructions`

Stores:
- Settlement reference
- Transaction reference
- Settlement status
- Settlement date
- Failure reason
- Created and updated timestamps

The two databases are independent and do not use cross-database foreign keys.

## 6. Prerequisites

To run the application using Docker:

- Docker Desktop
- Docker Compose

For local development:

- JDK 17
- Apache Maven 3.9+
- PostgreSQL 16 (if running without Docker)

## 7. Running the Application with Docker

Clone the repository:

```bash
git clone https://github.com/yusufherlambang/treasury-flow.git
cd treasury-flow
```

Build and start all services:

```bash
docker compose up -d --build
```

Check container status:

```bash
docker compose ps
```

View application logs:

```bash
docker compose logs -f transaction-service
docker compose logs -f settlement-service
```

The application endpoints are available at:

| Service | Base URL |
|---|---|
| Transaction Service | http://localhost:8081 |
| Settlement Service | http://localhost:8082 |
| PostgreSQL | localhost:5432 |

Stop the containers:

```bash
docker compose down
```

PostgreSQL data is stored in the persistent Docker volume `postgres_data`.

**Note:** Avoid `docker compose down -v` unless you intentionally want to delete the persistent database volume and its data.

## 8. Environment Configuration

The Docker Compose configuration supplies the following environment variables:

| Variable | Description |
|---|---|
| `SERVER_PORT` | Application server port |
| `DB_URL` | PostgreSQL JDBC connection URL |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `SETTLEMENT_SERVICE_URL` | Settlement Service base URL |
| `TRANSACTION_SERVICE_URL` | Transaction Service base URL |

Default Docker network service addresses:

- PostgreSQL: `postgres:5432`
- Transaction Service: `transaction-service:8081`
- Settlement Service: `settlement-service:8082`

The credentials in the provided Compose configuration are intended for local assessment/demo use. They should be replaced with secure credentials for production deployment.

## 9. Running Tests

Run tests independently for each microservice.

Transaction Service:

```bash
cd transaction-service
mvn clean package
```

Settlement Service:

```bash
cd settlement-service
mvn clean package
```

The project includes H2 test dependencies and test configuration to support application context tests without requiring the PostgreSQL containers.

## 10. Technical Assessment Coverage

| Requirement | Implementation |
|---|---|
| Spring IoC | Constructor-based dependency injection |
| Java Stream | Transaction analytics using `stream()`, `groupingBy()`, `counting()`, and `reducing()` |
| Intermediate Native SQL | PostgreSQL CTE, `GROUP BY`, `COUNT`, `SUM`, `CASE WHEN`, and date filtering |
| Containerization | Multi-stage Dockerfiles and Docker Compose |
| Microservices | Independent Transaction and Settlement services communicating through REST APIs |

## 11. API Documentation

For detailed endpoint definitions, request examples, response examples, and status handling, see [API_DOCUMENTATION.md](API_DOCUMENTATION.md).

## 12. License

This project was developed as a backend technical assessment and learning project.