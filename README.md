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

## Technology Stack

*   **Language**: Java 21
*   **UI Framework**: JavaFX 21
*   **Build Tool**: Maven
*   **Testing**: JUnit 4
*   **Dependencies**:
    *   `javafx-controls`: GUI components.
    *   `opencsv`: For reading/writing CSV data (mock clinic integration).
    *   `batik`: For SVG handling.

## Prerequisites

*   **Java Development Kit (JDK)**: Version 21 or higher.
*   **Maven**: Apache Maven 3.x.

## Getting Started

### Unfinished Features on the UI
* Search Information is showing clickable, but does not do anything
* The Advice section is a placeholder for now
* Basically everything in the settings page
* The search button on the bottom tab
* Booking and Results > My Appointments,not functional (,yet)
* cant log in for now, UI uses a dummy user information

### Installation

1.  Clone the repository:
    ```bash
    git clone <repository-url>
    ```
2.  Navigate to the project directory:
    ```bash
    cd pinecone
    ```

### Running the Application

To compile and run the application using Maven:

```bash
mvn clean javafx:run
```

### Running Tests

To execute the unit tests:

```bash
mvn test
```

## Project Structure

The project follows the standard Maven directory layout:

*   `src/main/java/org/example/`: Contains the source code.
    *   `PineconeUI.java`: The main application entry point and UI orchestration.
    *   `User.java`: Manages user data and state.
    *   `Notification.java`, `Appointment.java`, `TestResult.java`, `OrderTestKits.java`: Data models.
    *   `MessagesToClinic.java`: Handles mock communication with external clinic systems via CSV.
*   `src/test/java/org/example/`: Contains JUnit test classes.
*   `src/main/resources/`: Contains application resources (images, etc.).

## Authors

*   University of Southampton - SDDP 18 2025/26 Group Project
*   Egor Maksimov (em21g23@soton.ac.uk)
* Nadthawuth Ketnukkunn (nspk1g24@soton.ac.uk)
* Naomi Murphy (nm2g24@soton.ac.uk)
* Sam Lockie (stl1g24@soton.ac.uk)
* Tatenda Mashaya (trm2d22@soton.ac.uk)