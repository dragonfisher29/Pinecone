# Pinecone - Sexual Health Management App

Pinecone is a desktop application(for now, supposed to be a smartphone application) designed to help users manage their sexual health discreetly and efficiently. It provides a user-friendly interface for booking appointments, ordering home test kits, viewing test results, and accessing educational resources.

## Features

*   **Dashboard**: A welcome screen with quick access to key features and health articles.
*   **Bookings & Results**:
    *   **Book Appointments**: Schedule visits to sexual health clinics.
    *   **Order Home Test Kits**: discreetly order kits for Chlamydia, Gonorrhea, HIV, and Syphilis.
    *   **Order History**: View past orders and their status.
    *   **Test Results**: Securely view test results with clear interpretations (Negative, Positive, Waiting) and guidance on next steps.
*   **Notifications**: Stay updated with appointment reminders and test result alerts. Notifications track read/unread status.
*   **Education**: Access a library of articles written by health professionals.
*   **User Management**: Secure user profile handling.

### Local Admin Web (Appointments, Results, Home Kit Orders)

Start the local admin web browser (from the backend module):
```bash
cd backend
mvn -DskipTests compile
java -cp target/classes com.pinecone.cli.ResultEntryBrowser --backendUrl=https://pinecone-production-cc62.up.railway.app --port=3001
```

Step-by-step in the browser:
1.  Click **Load users**, then select a **User** (shown as `id - First Last`)
2.  Use the right sidebar (**Manage**) to choose what you want to manage:
    - **Appointments**: select an appointment, update its status, and create/update the result
    - **Home kit orders**: select an order and update its status
3.  If a result already exists for that appointment, the form loads it and **Save result updates the existing record**

## Technology Stack

### Frontend (JavaFX Desktop App)
*   **Language**: Java 21
*   **UI Framework**: JavaFX 21
*   **Build Tool**: Maven
*   **Testing**: JUnit 4
*   **Dependencies**:
    *   `javafx-controls`: GUI components.
    *   `opencsv`: For reading/writing CSV data (mock clinic integration).
    *   `batik`: For SVG handling.

### Backend (REST API)
*   **Language**: Java 21
*   **Framework**: Spring Boot 3.2.2
*   **Database**: PostgreSQL
*   **Build Tool**: Maven
*   **Testing**: JUnit 5, MockMvc

📖 **[View Backend Documentation](backend/README.md)** - Complete API documentation, setup instructions, and testing guide.

## Prerequisites

*   **Java Development Kit (JDK)**: Version 21 or higher.
*   **Maven**: Apache Maven 3.x.

## Getting Started

### Unfinished Features on the UI
* Search Information button on the Welcome screen is clickable but does not perform an action
* The Advice section on the Welcome screen is a placeholder
* Some sections in Settings (Appearance, Account, Privacy) are placeholders


### Installation

1.  Clone the repository:
    ```bash
    git clone <repository-url>
    ```
2.  Navigate to the project directory:
    ```bash
    cd pinecone
    ```

### Environment Setup

The frontend reads the backend URL from a `.env` file. Copy the example file before running:

```bash
cp .env.example .env
```

Then open `.env` and choose your target backend:

```dotenv
# Local backend (default) — requires the backend running on your machine
BACKEND_URL=http://localhost:8080

# Remote/production backend — comment out the line above and uncomment this one
# BACKEND_URL=https://pinecone-production-cc62.up.railway.app
```

To switch between local and remote, edit `.env` and swap which line is commented out.

### Running the Application

#### Frontend (JavaFX UI)

To compile and run the application using Maven:

```bash
mvn clean compile exec:java "-Dexec.mainClass=org.example.PineconeUI"
```

#### Backend (REST API)

See the [Backend README](backend/README.md) for detailed setup instructions.

Quick start:
```bash
# Start PostgreSQL
docker start pinecone-postgres

# Run the backend
cd backend
export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`

### Running Tests

#### Frontend Tests
To execute the frontend unit tests:

```bash
mvn test
```

Run specific test:
```bash
mvn test -Dtest=MessagesToClinicTest
```

#### Backend Tests
To execute the backend tests:

```bash
cd backend
export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home
mvn test
```

Run specific test:
```bash
mvn test -Dtest=UserControllerTest
```

## Project Structure

The project follows the standard Maven directory layout:

### Frontend (JavaFX)
*   `src/main/java/org/example/`: Contains the source code.
    *   `PineconeUI.java`: The main application entry point and UI orchestration.
    *   `User.java`: Manages user data and state.
    *   `Notification.java`, `Appointment.java`, `TestResult.java`, `OrderTestKits.java`: Data models.
    *   `MessagesToClinic.java`: Handles mock communication with external clinic systems via CSV.
*   `src/test/test/org/example/`: Contains JUnit test classes.
*   `src/main/resources/`: Contains application resources (images, etc.).

### Backend (Spring Boot REST API)
*   `backend/`: Spring Boot backend application
    *   `src/main/java/com/pinecone/`: Backend source code
        *   `controller/`: REST API controllers
        *   `service/`: Business logic layer
        *   `repository/`: Data access layer
        *   `entity/`: JPA entities
    *   `src/test/java/com/pinecone/`: Backend test classes

📖 **For detailed backend structure, see [Backend README](backend/README.md)**

## Authors

*   University of Southampton - SDDP 18 2025/26 Group Project
*   Egor Maksimov (em21g23@soton.ac.uk)
* Nadthawuth Ketnukkunn (nspk1g24@soton.ac.uk)
* Naomi Murphy (nm2g24@soton.ac.uk)
* Sam Lockie (stl1g24@soton.ac.uk)
* Tatenda Mashaya (trm2d22@soton.ac.uk)
