# Task Management API

## Overview

This project is a RESTful API designed for task management, allowing users to create, retrieve, update, and delete tasks. It uses PostgreSQL for reliable data persistence.

The API was developed as a personal project to practice backend development and strengthen practical knowledge of Java and Spring Boot.

## Technologies

The project was built using the following technologies, grouped by responsibility:

- **Backend:** Java and Spring Boot.
- **Data Persistence:** Spring Data JPA, Hibernate, and PostgreSQL.
- **Database Migrations:** Flyway.
- **Infrastructure and Containerization:** Docker Compose.
- **Build and Dependency Management:** Maven.
- **Testing:** JUnit 5, Mockito, and MockMvc.

## Features

The API currently supports:

- Creating tasks with a required title and an optional description.
- Retrieving all tasks.
- Retrieving a task by its ID.
- Updating the title of an existing task.
- Deleting tasks.
- Validating incoming requests using Jakarta Bean Validation.
- Returning appropriate HTTP status codes for successful operations and errors.
- Persisting task data in PostgreSQL.
- Managing database schema changes with Flyway.
- Separating API request and response DTOs from JPA entities.
- Automated unit, persistence integration, and HTTP tests.

Task descriptions are optional and limited to 500 characters.

## Architecture

The application follows a layered architecture to separate HTTP handling, business logic, and data persistence.

```text
Client (Postman / HTTP)
         |
         v
   TaskController
         |
         v
     TaskService
         |
         v
    TaskRepository
         |
         v
 Spring Data JPA
     / Hibernate
         |
         v
     PostgreSQL
```

### Main Components

| Component | Responsibility |
|---|---|
| `TaskController` | Handles HTTP requests and responses |
| `TaskService` | Implements application logic and transaction management |
| `TaskRepository` | Provides database access through Spring Data JPA |
| `Task` | Represents the persisted JPA entity |
| `CreateTaskRequest` | Defines and validates task creation input |
| `UpdateTaskRequest` | Defines task update input |
| `TaskResponse` | Defines the data returned by the API |
| `GlobalExceptionHandler` | Handles application exceptions and HTTP error responses |

The application uses constructor-based dependency injection.

The update operation also demonstrates transaction management and Hibernate dirty checking.

## Getting Started

### Prerequisites

To run the project locally, you will need:

- Java (the project's Maven configuration targets Java 17).
- Docker with Docker Compose.
- Git.
- Maven, or the Maven Wrapper included in the repository.

The application runs on port `8080` by default, while PostgreSQL is exposed on `localhost:5432`.

### 1. Clone the repository

```bash
git clone <REPOSITORY_URL>
cd task-api
```

Replace `<REPOSITORY_URL>` with the GitHub repository URL after publication.

### 2. Configure environment variables

Create a local `.env` file using the provided template.

On Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

On Linux or macOS:

```bash
cp .env.example .env
```

Edit `.env` and replace the example password with your own local PostgreSQL password.

```dotenv
DB_PASSWORD=your_local_password
```

The `.env` file is excluded from Git and should not be committed.

**Important:** Docker Compose reads the `.env` file, but a Spring Boot application started separately does not automatically inherit its variables.

Before running the Java application or its integration tests, make sure `DB_PASSWORD` is also available in the application's environment.

For example, in Windows PowerShell:

```powershell
$env:DB_PASSWORD = Read-Host "PostgreSQL password"
```

Alternatively, configure the environment variable through your IDE's run configuration.

Use the same password configured for PostgreSQL.

### 3. Start PostgreSQL

From the project root directory, execute:

```bash
docker compose up -d
```

This starts PostgreSQL using the configuration defined in `compose.yaml`.

To check the container status:

```bash
docker compose ps
```

To stop the service without deleting its persistent data:

```bash
docker compose down
```

**Note:** PostgreSQL data is stored in a named Docker volume. Avoid removing the volume unless you intentionally want to delete the local database data.

### 4. Run the application

Make sure PostgreSQL is running and the `DB_PASSWORD` environment variable is configured.

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

On Linux or macOS:

```bash
./mvnw spring-boot:run
```

Alternatively, run `TaskApiApplication` directly through your IDE.

The API should become available at:

```text
http://localhost:8080
```

During startup, Flyway applies any pending database migrations before Hibernate validates the database schema.

## API Endpoints

| Method | Endpoint | Description | Success Status |
|---|---|---|---|
| `GET` | `/tasks` | Retrieve all tasks | `200 OK` |
| `GET` | `/tasks/{id}` | Retrieve a task by ID | `200 OK` |
| `POST` | `/tasks` | Create a task | `201 Created` |
| `PATCH` | `/tasks/{id}` | Update a task's title | `200 OK` |
| `DELETE` | `/tasks/{id}` | Delete a task | `204 No Content` |

Requests for nonexistent task IDs return `404 Not Found` where applicable.

Invalid request data returns `400 Bad Request`.

### Create a Task

**Request**

```http
POST /tasks
Content-Type: application/json
```

```json
{
  "title": "Study Java",
  "description": "Review Collections and Streams"
}
```

**Example Response — 201 Created**

```json
{
  "id": 1,
  "title": "Study Java",
  "description": "Review Collections and Streams",
  "completed": false
}
```

The `description` field is optional. When omitted, its value is `null`.

### Retrieve All Tasks

```http
GET /tasks
```

Returns a JSON array containing the available tasks.

### Retrieve a Task by ID

```http
GET /tasks/1
```

Returns the corresponding task, or `404 Not Found` if it does not exist.

### Update a Task

**Request**

```http
PATCH /tasks/1
Content-Type: application/json
```

```json
{
  "title": "Learn Spring Boot"
}
```

The current PATCH implementation updates the task title while preserving the other task attributes.

### Delete a Task

```http
DELETE /tasks/1
```

Returns `204 No Content` when the task is deleted successfully.

### Request Validation

The API applies validation rules to incoming requests.

Examples include:

- Task titles must not be null, empty, or blank.
- Task descriptions must not exceed 500 characters.
- Descriptions may be omitted during task creation.

Invalid requests return HTTP `400 Bad Request`.

## Database Migrations

The project uses Flyway to version and manage PostgreSQL schema changes.

Migration files are located in:

```text
src/main/resources/db/migration/
```

### Migration History

| Version | Migration | Purpose |
|---|---|---|
| V1 | `V1__create_task_table.sql` | Creates the initial task table |
| V2 | `V2__add_task_description.sql` | Adds the optional description column |

The initial development database was created using Hibernate and subsequently registered with Flyway through a version 1 baseline.

For a new, empty database, the versioned SQL migrations define the schema.

The Hibernate configuration uses:

```properties
spring.jpa.hibernate.ddl-auto=validate
```

This allows Hibernate to validate the database structure rather than automatically changing it.

Flyway is responsible for applying schema migrations.

## Testing

The project includes **29 automated tests**, all passing at the latest verified full-suite execution.

The tests are organized into three main categories.

### 1. Unit Tests

**Class:** `TaskServiceTest`

**Tools:** JUnit 5 and Mockito.

These tests verify service behavior in isolation, using a mocked `TaskRepository`.

Examples include:

- Task creation.
- Task retrieval.
- Title validation.
- Updating tasks.
- Deleting existing and nonexistent tasks.
- Handling optional descriptions.
- Verifying repository interactions.

Unit tests do not require a PostgreSQL connection.

### 2. Persistence Integration Tests

**Class:** `TaskRepositoryIntegrationTest`

**Tools:** JUnit 5, Spring Boot, Spring Data JPA, Hibernate, and PostgreSQL.

These tests verify actual database operations, including:

- Saving entities.
- Generating identifiers.
- Retrieving persisted data.
- Updating entities.
- Deleting entities.
- Persisting and retrieving task descriptions.

The tests use Spring-managed transactions for rollback and `EntityManager.flush()` / `clear()` to verify persistence behavior.

They also support the study of JPA persistence contexts and Hibernate dirty checking.

### 3. Web Layer Tests

**Class:** `TaskControllerTest`

**Tools:** JUnit 5, Spring Boot, and MockMvc.

These tests validate HTTP behavior, including:

- Endpoint routing.
- HTTP status codes.
- JSON responses.
- Request validation.
- Successful CRUD operations.
- Error scenarios involving invalid requests or nonexistent tasks.

In the current configuration, these tests load the Spring application context and use the real repository and PostgreSQL. Therefore, they are integration tests exercising the web layer.

### Running Tests

Make sure PostgreSQL is running and `DB_PASSWORD` is available to the Java process.

On Windows:

```powershell
.\mvnw.cmd test
```

On Linux or macOS:

```bash
./mvnw test
```

Tests can also be run individually or by class from an IDE.

**Note:** The number of passing tests reflects the latest verified execution and is not a code coverage percentage.

## Development Notes

This project was created as a hands-on backend learning exercise.

Some of the concepts practiced during development include:

- REST API design and HTTP status codes.
- Layered application architecture.
- Constructor-based dependency injection.
- Spring Data JPA repositories.
- Relational database persistence.
- Entity lifecycle and Hibernate dirty checking.
- Transaction management with `@Transactional`.
- Database migrations with Flyway.
- Request validation using Jakarta Bean Validation.
- Separation of JPA entities and API DTOs.
- Mock-based unit testing.
- Integration testing with PostgreSQL.
- Automated HTTP testing with MockMvc.
- Git version control and Docker Compose.

## Possible Future Improvements

Potential improvements include:

- Adding support for updating task descriptions and completion status.
- Introducing pagination and filtering for task listing.
- Implementing automated tests for additional edge cases.
- Using a dedicated test database or Testcontainers for improved test isolation.
- Containerizing the Spring Boot application itself.
- Adding API documentation with OpenAPI/Swagger.
- Implementing CI workflows to execute tests automatically.

These are potential future improvements, not features currently implemented.

## Project Status

The API implements its planned basic CRUD operations, PostgreSQL persistence, Flyway migrations, and automated tests.

This is a personal backend development project built for learning and portfolio purposes. It has not been presented as a production deployment.