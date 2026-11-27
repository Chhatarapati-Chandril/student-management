# Student Management API

A production-grade Spring Boot REST API for managing students, course enrollments, and role-based access control.

## Tech Stack

- **Java 21** & **Spring Boot 4.1.1**
- **Spring Data JPA** (Hibernate `validate`, JPA Auditing, `@EntityGraph`, soft deletes via `@SQLRestriction`)
- **Flyway** (`flyway-core`, `flyway-mysql`) for versioned MySQL schema migrations
- **Spring Security** with stateless **JWT** authentication (`jjwt`) and method-level RBAC (`@EnableMethodSecurity`)
- **RFC 9457 `ProblemDetail`** standardized error responses
- **Springdoc OpenAPI / Swagger UI** (`/swagger-ui.html`)
- **Testcontainers** (`MySQLContainer`) + **MockMvc** for integration testing

## Project Structure

```text
src/main/java/com/example/ucs067/studentmanagement/
├── config/       # OpenAPI (Bearer JWT) configuration
├── controller/   # REST controllers (/api/v1/auth, /students, /courses, /health)
├── dto/          # Immutable Java record request/response DTOs
├── entity/       # JPA entities (Student, Course, User, Role)
├── exception/    # Custom exceptions & RFC 9457 GlobalExceptionHandler
├── mapper/       # Entity <-> DTO mappers
├── repository/   # Spring Data JPA repositories with @EntityGraph
├── security/     # JwtService, JwtAuthenticationFilter, SecurityConfig
└── service/      # @Transactional service layer
```

## Configuration

The application uses externalized configuration in `src/main/resources/application.yml` with local development defaults in `src/main/resources/application-dev.yml`.

### Environment Variables

| Variable | Description | Dev Default |
| :--- | :--- | :--- |
| `DB_URL` | MySQL JDBC URL | `jdbc:mysql://localhost:3306/studentdb?createDatabaseIfNotExist=true` |
| `DB_USERNAME` | MySQL username | `root` |
| `DB_PASSWORD` | MySQL password | `12345` |
| `JWT_SECRET` | HMAC-SHA256 signing secret (256-bit+) | Dev-only fallback in `application-dev.yml` |
| `JWT_EXPIRATION_MS` | Token expiration in milliseconds | `86400000` |
| `SERVER_PORT` | HTTP server port | `8081` |

## Running Locally

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Once running, open Swagger UI at:

- `http://localhost:8081/swagger-ui.html`

## API Endpoints

### Auth & Health (Public)
- `POST /api/v1/auth/register` — Register a user (`ROLE_STUDENT` or `ROLE_ADMIN`) and receive a JWT
- `POST /api/v1/auth/login` — Authenticate and receive a JWT
- `GET /api/v1/health` — Service health check

### Students (`/api/v1/students`)
- `GET /api/v1/students` (`ROLE_STUDENT`, `ROLE_ADMIN`) — List all active students with courses
- `GET /api/v1/students/{id}` (`ROLE_STUDENT`, `ROLE_ADMIN`) — Get student by ID
- `GET /api/v1/students/search/name/{name}` (`ROLE_STUDENT`, `ROLE_ADMIN`) — Exact name search
- `GET /api/v1/students/search/name/contains/{keyword}` (`ROLE_STUDENT`, `ROLE_ADMIN`) — Substring name search
- `GET /api/v1/students/search/email/{email}` (`ROLE_STUDENT`, `ROLE_ADMIN`) — Email search
- `GET /api/v1/students/page` (`ROLE_STUDENT`, `ROLE_ADMIN`) — Paginated student list
- `GET /api/v1/students/sort/name` (`ROLE_STUDENT`, `ROLE_ADMIN`) — Students sorted by name
- `POST /api/v1/students` (`ROLE_ADMIN`) — Create a student (`201 Created` + `Location`)
- `PUT /api/v1/students/{id}` (`ROLE_ADMIN`) — Update a student
- `DELETE /api/v1/students/{id}` (`ROLE_ADMIN`) — Soft-delete a student (`204 No Content`)
- `POST /api/v1/students/{studentId}/courses` (`ROLE_ADMIN`) — Enroll a course for a student

### Courses (`/api/v1/courses`)
- `GET /api/v1/courses` (`ROLE_STUDENT`, `ROLE_ADMIN`) — List all courses
- `GET /api/v1/courses/{id}` (`ROLE_STUDENT`, `ROLE_ADMIN`) — Get course by ID
- `PUT /api/v1/courses/{id}` (`ROLE_ADMIN`) — Update a course
- `DELETE /api/v1/courses/{id}` (`ROLE_ADMIN`) — Delete a course (`204 No Content`)

## Running Tests

Integration tests use Testcontainers (`mysql:8.4`), so a running Docker daemon is required:

```bash
./mvnw test
```
