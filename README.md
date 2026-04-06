# Finance Dashboard Backend

A production-ready REST API backend for a **Finance Data Processing and Access Control Dashboard**, built with **Java 17 + Spring Boot 3.2**.

---

## Tech Stack

| Layer          | Technology                          |
|----------------|-------------------------------------|
| Language       | Java 17                             |
| Framework      | Spring Boot 3.2                     |
| Security       | Spring Security 6 + JWT (jjwt 0.12) |
| Persistence    | Spring Data JPA + Hibernate         |
| Database       | H2 (in-memory, zero-config)         |
| Validation     | Jakarta Bean Validation             |
| API Docs       | SpringDoc OpenAPI 2 (Swagger UI)    |
| Build Tool     | Maven 3.9+                          |
| Boilerplate    | Lombok                              |

---

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.9+

### Run the application

```bash
# Clone / unzip the project
cd finance-dashboard

# Build and run
mvn spring-boot:run
```

The server starts at **http://localhost:8080**

### Swagger UI
Open **http://localhost:8080/swagger-ui.html** in your browser — every endpoint is documented and testable from the UI.

### H2 Console (inspect the database)
Open **http://localhost:8080/h2-console**  
- JDBC URL: `jdbc:h2:mem:financedb`
- Username: `sa`
- Password: *(leave blank)*

---

## Default Users (seeded on startup)

| Username  | Password     | Role     | Permissions                            |
|-----------|--------------|----------|----------------------------------------|
| `admin`   | `admin123`   | ADMIN    | Full access — users + records + dashboard |
| `analyst` | `analyst123` | ANALYST  | Read records + dashboard               |
| `viewer`  | `viewer123`  | VIEWER   | Dashboard summary only                 |

16 sample financial records across 6 months are also seeded automatically.

---

## API Reference

### Authentication

| Method | Endpoint          | Access | Description            |
|--------|-------------------|--------|------------------------|
| POST   | `/api/auth/login` | Public | Login → receive JWT    |

**Login example:**
```json
POST /api/auth/login
{
  "username": "admin",
  "password": "admin123"
}
```
Response:
```json
{
  "token": "eyJhbGci...",
  "tokenType": "Bearer",
  "username": "admin",
  "email": "admin@finance.com",
  "role": "ADMIN"
}
```

Use the token in all subsequent requests:
```
Authorization: Bearer eyJhbGci...
```

---

### User Management *(ADMIN only)*

| Method | Endpoint                    | Description                        |
|--------|-----------------------------|------------------------------------|
| POST   | `/api/users`                | Create a new user                  |
| GET    | `/api/users`                | List all users (filter by `?role=`) |
| GET    | `/api/users/{id}`           | Get user by ID                     |
| PUT    | `/api/users/{id}`           | Update user (email/password/role)  |
| PATCH  | `/api/users/{id}/status`    | Activate/deactivate (`?active=true/false`) |
| DELETE | `/api/users/{id}`           | Permanently delete a user          |

**Create user example:**
```json
POST /api/users
{
  "username": "john",
  "email": "john@example.com",
  "password": "secret123",
  "role": "ANALYST"
}
```

---

### Financial Records

| Method | Endpoint           | Access         | Description                       |
|--------|--------------------|----------------|-----------------------------------|
| POST   | `/api/records`     | ADMIN          | Create a financial record         |
| GET    | `/api/records`     | ANALYST, ADMIN | List records (paginated + filtered) |
| GET    | `/api/records/{id}`| ANALYST, ADMIN | Get single record                 |
| PUT    | `/api/records/{id}`| ADMIN          | Update a record                   |
| DELETE | `/api/records/{id}`| ADMIN          | Soft-delete a record              |

**Query parameters for GET `/api/records`:**
| Param       | Type        | Example          | Description                    |
|-------------|-------------|------------------|--------------------------------|
| `type`      | enum        | `INCOME`         | Filter by INCOME or EXPENSE    |
| `category`  | string      | `Salary`         | Case-insensitive exact match   |
| `startDate` | yyyy-MM-dd  | `2025-01-01`     | From this date (inclusive)     |
| `endDate`   | yyyy-MM-dd  | `2025-12-31`     | Up to this date (inclusive)    |
| `page`      | int         | `0`              | Page number (0-based)          |
| `size`      | int         | `10`             | Page size (max 100)            |

**Create record example:**
```json
POST /api/records
{
  "amount": 85000.00,
  "type": "INCOME",
  "category": "Salary",
  "date": "2025-04-01",
  "notes": "Monthly salary"
}
```

---

### Dashboard & Analytics

| Method | Endpoint                  | Access                   | Description                        |
|--------|---------------------------|--------------------------|------------------------------------|
| GET    | `/api/dashboard/summary`  | VIEWER, ANALYST, ADMIN   | Full dashboard summary             |
| GET    | `/api/dashboard/categories` | VIEWER, ANALYST, ADMIN | List all distinct categories       |

**Summary response structure:**
```json
{
  "totalIncome": 267000.00,
  "totalExpenses": 40000.00,
  "netBalance": 227000.00,
  "totalRecords": 16,
  "categoryWiseTotals": {
    "Salary": { "INCOME": 229000.00 },
    "Rent":   { "EXPENSE": 6700.00 },
    "..."
  },
  "recentActivity": [ ...last 10 records... ],
  "monthlyTrend": [
    {
      "year": 2025, "month": 1, "monthLabel": "Jan 2025",
      "income": 90000.00, "expenses": 15000.00, "net": 75000.00
    },
    "..."
  ]
}
```

---

## Role-Based Access Control (RBAC)

| Action                     | VIEWER | ANALYST | ADMIN |
|----------------------------|:------:|:-------:|:-----:|
| Login                      | ✅     | ✅      | ✅    |
| View dashboard summary     | ✅     | ✅      | ✅    |
| View categories            | ✅     | ✅      | ✅    |
| View/filter records        | ❌     | ✅      | ✅    |
| Create records             | ❌     | ❌      | ✅    |
| Update records             | ❌     | ❌      | ✅    |
| Delete records (soft)      | ❌     | ❌      | ✅    |
| Create/manage users        | ❌     | ❌      | ✅    |
| View user list             | ❌     | ❌      | ✅    |

RBAC is enforced at two layers:
1. **URL-level** — `SecurityConfig.java` restricts HTTP methods per role
2. **Method-level** — `@PreAuthorize("hasRole('ADMIN')")` on controller methods

---

## Project Structure

```
src/
├── main/
│   ├── java/com/finance/dashboard/
│   │   ├── FinanceDashboardApplication.java
│   │   ├── config/
│   │   │   ├── DataSeeder.java          # Seeds default users + sample records
│   │   │   ├── JpaConfig.java           # Enables JPA auditing
│   │   │   ├── OpenApiConfig.java       # Swagger/OpenAPI configuration
│   │   │   └── SecurityConfig.java      # JWT filter chain + RBAC rules
│   │   ├── controller/
│   │   │   ├── AuthController.java
│   │   │   ├── DashboardController.java
│   │   │   ├── FinancialRecordController.java
│   │   │   └── UserController.java
│   │   ├── dto/
│   │   │   ├── request/                 # Validated input DTOs
│   │   │   └── response/               # Output DTOs (no entity leakage)
│   │   ├── entity/
│   │   │   ├── FinancialRecord.java     # Soft-delete, JPA auditing
│   │   │   ├── Role.java
│   │   │   ├── TransactionType.java
│   │   │   └── User.java
│   │   ├── exception/
│   │   │   ├── GlobalExceptionHandler.java
│   │   │   ├── AccessDeniedException.java
│   │   │   ├── DuplicateResourceException.java
│   │   │   └── ResourceNotFoundException.java
│   │   ├── repository/
│   │   │   ├── FinancialRecordRepository.java  # Custom JPQL queries
│   │   │   └── UserRepository.java
│   │   ├── security/
│   │   │   ├── JwtAuthenticationFilter.java
│   │   │   ├── JwtUtil.java
│   │   │   ├── UserDetailsServiceImpl.java
│   │   │   └── UserPrincipal.java
│   │   └── service/
│   │       ├── AuthService.java
│   │       ├── DashboardService.java
│   │       ├── FinancialRecordService.java
│   │       ├── UserService.java
│   │       └── impl/
│   │           ├── AuthServiceImpl.java
│   │           ├── DashboardServiceImpl.java
│   │           ├── FinancialRecordServiceImpl.java
│   │           └── UserServiceImpl.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/finance/dashboard/
        ├── controller/
        │   ├── AuthControllerTest.java
        │   ├── DashboardControllerTest.java
        │   └── FinancialRecordControllerTest.java
        ├── service/
        │   └── UserServiceTest.java
        └── util/
            └── TestTokenHelper.java
```

---

## Design Decisions & Assumptions

### Database
- **H2 in-memory** is used so the project runs instantly with zero configuration.
- Switching to PostgreSQL or MySQL requires only changing 3 lines in `application.properties` and adding the driver dependency to `pom.xml`.

### Soft Delete
- Financial records are **never hard-deleted** — a `deleted` boolean flag is set to `true`. All queries filter `WHERE deleted = false`. This preserves audit history.

### JWT Authentication
- Tokens expire after **24 hours** (configurable via `app.jwt.expiration-ms`).
- The secret key is a Base64-encoded 256-bit value stored in `application.properties`. In production, this should come from environment variables or a secrets manager.

### Pagination
- Record listing is paginated by default (page size 10, max 100).
- The `PageResponse<T>` wrapper includes `totalElements`, `totalPages`, `page`, `size`, and `last` for easy frontend integration.

### Validation
- All request bodies are validated with Jakarta Bean Validation (`@NotBlank`, `@NotNull`, `@DecimalMin`, etc.).
- A `GlobalExceptionHandler` returns structured JSON errors with appropriate HTTP status codes.

### Separation of Concerns
- Controllers handle HTTP only — no business logic.
- Services contain all business rules.
- Repositories handle data access with custom JPQL queries.
- DTOs are used for both input and output — JPA entities are never exposed directly.

---

## Running Tests

```bash
mvn test
```

Tests included:
- `AuthControllerTest` — login success, wrong password, blank input
- `FinancialRecordControllerTest` — role-based access, filtering, validation
- `DashboardControllerTest` — access by all roles, unauthenticated rejection
- `UserServiceTest` — unit tests with Mockito for create, duplicate, not found, delete

---

## Environment Configuration

All configurable values are in `src/main/resources/application.properties`:

```properties
# Change port
server.port=8080

# Switch to PostgreSQL (add driver to pom.xml first)
spring.datasource.url=jdbc:postgresql://localhost:5432/financedb
spring.datasource.username=postgres
spring.datasource.password=yourpassword
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect

# JWT
app.jwt.secret=your-256-bit-base64-encoded-secret
app.jwt.expiration-ms=86400000
```
