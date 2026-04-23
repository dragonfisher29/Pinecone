# Pinecone Backend API

Spring Boot REST API for the Pinecone sexual health application.

## 🚀 Tech Stack

- **Java 21** - Programming language
- **Spring Boot 3.2.2** - Application framework
- **Spring Data JPA** - Data persistence
- **PostgreSQL** - Database
- **Lombok** - Boilerplate code reduction
- **JUnit 5 & MockMvc** - Testing
- **Maven** - Build tool

## 📋 Prerequisites

- Java 21 (OpenJDK Temurin recommended)
- Maven 3.9+
- Docker (for PostgreSQL)
- PostgreSQL database running in Docker


## 🔧 Setup & Configuration

### 1. Start PostgreSQL Database

```bash
docker start pinecone-postgres
```

If the container doesn't exist, create it:
```bash
docker run --name pinecone-postgres \
  -e POSTGRES_DB=pinecone \
  -e POSTGRES_USER=pinecone \
  -e POSTGRES_PASSWORD=pinecone \
  -p 5432:5432 \
  -d postgres:15
```

### 2. Set Java Home

```bash
export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home
```

### 3. Run the Application

```bash
cd /Users/egormaksimov/Documents/PROGRAMMING/pinecone/backend
mvn spring-boot:run
```

The API will be available at: `http://localhost:8080`

## 📡 API Endpoints

### Health Check
```
GET /api/health
```
Returns application health status.

### Users API
```
GET    /api/users              - Get all users
GET    /api/users/{id}         - Get user by ID
GET    /api/users/email/{email} - Get user by email
POST   /api/users              - Create new user
PUT    /api/users/{id}         - Update user
DELETE /api/users/{id}         - Delete user
```

### Articles API
```
GET    /api/articles                    - Get all articles
GET    /api/articles?publishedOnly=true - Get published articles only
POST   /api/articles                    - Create new article
PUT    /api/articles/{id}               - Update article
```

### Appointments API
```
GET    /api/appointments                 - Get all appointments
GET    /api/appointments/{id}            - Get appointment by ID
GET    /api/appointments/user/{userId}   - Get appointments for a user
GET    /api/appointments/status/{status} - Get appointments by status
POST   /api/appointments/user/{userId}   - Create appointment for user
PUT    /api/appointments/{id}            - Update appointment
PATCH  /api/appointments/{id}/status     - Update appointment status only
DELETE /api/appointments/{id}            - Delete appointment
```

**Appointment Statuses:** `SCHEDULED`, `CONFIRMED`, `COMPLETED`, `CANCELLED`

### Clinics API
```
GET    /api/clinics                       - Get all clinics
```

Clinic fields include `name`, plus optional `contact` and `email`.

### Results API
```
POST   /api/results                       - Create a new result
GET    /api/results/{id}                  - Get result by ID
GET    /api/results/user/{userId}         - Get results for a user
PUT    /api/results/{id}                  - Update an existing result
```

### Home Kit Orders API
```
POST   /api/home-kits/orders/user/{userId}  - Create a new home kit order for user
GET    /api/home-kits/orders/user/{userId}  - Get home kit orders for a user
PATCH  /api/home-kits/orders/{orderId}/status - Update order status only
```

**Order Statuses:** `PROCESSING`, `SHIPPED`, `DELIVERED`, `CANCELLED`

## 🧪 Testing

### Run All Tests
```bash
export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=UserControllerTest
mvn test -Dtest=ArticleControllerTest
mvn test -Dtest=AppointmentControllerTest
mvn test -Dtest=HealthControllerTest
```

### Test Coverage
- ✅ **33 tests** covering all controllers
- ✅ Unit tests with MockMvc
- ✅ Service layer mocking
- ✅ Success and error scenarios
- ✅ Validation testing

## 📦 Build

### Compile the Project
```bash
mvn clean compile
```

### Package as JAR
```bash
mvn clean package
```

The JAR will be created in `target/pinecone-backend-1.0.0.jar`

### Run the JAR
```bash
java -jar target/pinecone-backend-1.0.0.jar
```

## �️ Admin Web UI (Result Entry Browser)

A lightweight local web UI for clinic staff to manage appointments, home kit orders, and enter results.

### Compile and run (local backend)
```bash
cd backend
mvn -DskipTests compile
java -cp target/classes com.pinecone.cli.ResultEntryBrowser \
  --backendUrl=http://localhost:8080 \
  --port=3001
```

### Point at a remote / production backend
```bash
java -cp target/classes com.pinecone.cli.ResultEntryBrowser \
  --backendUrl=https://pinecone-production-cc62.up.railway.app \
  --port=3001
```

### Make the UI accessible on your local network (not just localhost)
```bash
java -cp target/classes com.pinecone.cli.ResultEntryBrowser \
  --host=0.0.0.0 \
  --backendUrl=http://localhost:8080 \
  --port=3001
```

### CLI flags
| Flag | Default | Description |
|---|---|---|
| `--backendUrl=` | `http://localhost:8080` | Base URL of the Spring Boot backend |
| `--port=` | `3001` | Port the admin UI listens on |
| `--host=` | `localhost` | Host/interface the admin UI binds to |
| `--userId=` | _(none)_ | Pre-select a user on page load |

The page opens automatically in your browser. Press `Ctrl+C` to stop.

## �🐳 Docker

### Build Backend with Docker (if Dockerfile exists)
```bash
docker build -t pinecone-backend .
```

### Run with Docker Compose
```bash
docker-compose up
```

