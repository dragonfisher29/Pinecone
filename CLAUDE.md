# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Pinecone is a JavaFX desktop application for managing sexual health (appointments, home test kits, results, articles). It is a university group project (University of Southampton SDDP 2025/26) with a Spring Boot backend and PostgreSQL database.

## Commands

### Frontend (root directory)

```bash
# Run the UI
mvn clean javafx:run

# Run all tests
mvn test

# Run a single test
mvn test -Dtest=MessagesToClinicTest
```

### Backend (`backend/` directory)

```bash
# Start PostgreSQL container
docker start pinecone-postgres

# Run the backend (requires PostgreSQL running)
mvn spring-boot:run
# Backend runs on http://localhost:8080

# Run all tests
mvn test

# Run a single test
mvn test -Dtest=UserControllerTest

# Run the admin web UI (for entering results/appointments)
cd backend
mvn -DskipTests compile
java -cp target/classes com.pinecone.cli.ResultEntryBrowser --backendUrl=http://localhost:8080 --port=3001
```

### Docker (backend + PostgreSQL)

```bash
cd backend
docker-compose up
# Then run frontend separately with mvn clean javafx:run from root
```

### First-time PostgreSQL setup

```bash
docker run --name pinecone-postgres \
  -e POSTGRES_DB=pinecone_db \
  -e POSTGRES_USER=pinecone_user \
  -e POSTGRES_PASSWORD=pinecone_pass \
  -p 5432:5432 \
  -d postgres:15
```

## Architecture

**Monorepo layout:** root = JavaFX frontend module, `backend/` = Spring Boot module. Each has its own `pom.xml`.

### Frontend (`src/main/java/org/example/`)

- `PineconeApp.java` — entry point; checks JWT via `TokenManager`, routes to `LoginUI` or `PineconeUI`
- `PineconeUI.java` — main UI (~2900 lines), orchestrates all screens and navigation
- `auth/TokenManager.java` — singleton that stores/retrieves the JWT token
- `client/BaseHttpClient.java` — base HTTP client using Java `HttpClient` + Jackson; subclassed by `AppointmentClient`, `HomeKitClient`, `AuthenticationService`, etc.
- `dto/` — request/response DTOs matching backend JSON

### Backend (`backend/src/main/java/com/pinecone/`)

Standard layered Spring Boot structure: `controller/` → `service/` → `repository/` (Spring Data JPA) → PostgreSQL.

- `config/SecurityConfig.java` — JWT filter, CORS config, stateless sessions
- `util/JwtUtil.java` — token generation/validation (JJWT 0.12.3), 7-day expiry
- `cli/ResultEntryBrowser.java` — embedded Jetty web UI for clinic staff to enter results

### Data flow

1. Frontend HTTP clients call `http://localhost:8080` with `Authorization: Bearer <token>`
2. Backend validates JWT, processes request, persists via JPA entities
3. JWT stored on disk by `TokenManager`; re-used across app restarts

### Key entities

`User`, `Appointment`, `Result`, `HomeKitOrder`, `HomeKit`, `Article`, `Clinic`, `ClinicClosure`

### CSV mock integration

`MessagesToClinic.java` reads/writes `mockClinicAppointments.csv` and `mockClinicTests.csv` — a legacy mock for clinic communication, still used by some frontend tests.
