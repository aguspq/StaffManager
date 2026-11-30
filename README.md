# StaffManager | REST API for Organizational Management

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.3-brightgreen?style=for-the-badge&logo=springboot)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue?style=for-the-badge&logo=postgresql)
![Docker](https://img.shields.io/badge/Docker-Compose-blue?style=for-the-badge&logo=docker)

**StaffManager** is a REST API built with **Java 21** and **Spring Boot 3.4.3** to manage departments, employees, project assignments, and stateless **JWT** authentication.

The project focuses on clear layer separation, explicit transactions, versioned Flyway migrations, and real PostgreSQL integration tests using Testcontainers.

---

## 🏗️ Architectural Decisions

* **DTO & MapStruct Mapping:** Separation between JPA entities and DTOs using **MapStruct** (`EmployeeMapper`, `ProjectMapper`) to avoid exposing persistence models directly through the API.
* **Constructor Injection:** Constructor-based dependency injection across services and controllers to keep dependencies explicit and simplify testing.
* **Global Error Handling:** Centralized exception handling via `@RestControllerAdvice` (`GlobalExceptionHandler`) returning consistent `ErrorMessage` payloads for domain errors, missing resources, and validation failures (`server.error.include-stacktrace=never`).
* **Stateless Security (JWT):** Authentication via `POST /auth/log-in`, BCrypt password hashing, and token validation via `JwtTokenValidator` in a stateless Spring Security 6 configuration.

## 🔗 Persistence & Domain Rules

* **Schema Validation & Flyway:** Schema managed with `V1__create_initial_schema.sql` and `spring.jpa.hibernate.ddl-auto=validate`, with `spring.jpa.open-in-view=false`.
* **Defensive Entity Helpers:** Entity helper methods (such as `addProject`) to keep bidirectional relationships between employees and projects synchronized.
* **Soft Delete:** Logical deletion via active state flags (`isactive` in the database schema / `isActive` on entities) and controlled disassociation when deactivating departments or reassigning employees.
* **Transactional Business Rules:** Active-entity validation and a **maximum of 3 projects per employee** enforced within `@Transactional` service operations.

## 🛠️ Tech Stack

| Component | Technology |
| :--- | :--- |
| **Runtime** | Java 21 (Eclipse Temurin 21.0.2) |
| **Framework** | Spring Boot 3.4.3, Spring Security 6, JJWT 0.12.6 |
| **Persistence & Migrations** | Spring Data JPA / Hibernate 6.6, Flyway 10.20, PostgreSQL 15 |
| **Mapping & Docs** | MapStruct 1.6.3, SpringDoc OpenAPI 2.8.5 (Swagger UI) |
| **Testing & Infra** | JUnit 5, Mockito, Testcontainers 1.20.5, Docker Compose / OrbStack, Maven (`./mvnw`) |

## ⚙️ Installation & Setup

1. **Clone the repository:**

```bash
git clone [https://github.com/aguspq/StaffManager.git](https://github.com/aguspq/StaffManager.git)
cd StaffManager
```

2. **Configure environment variables:**
Create a .env file in the project root (the default active profile is dev and loads optional:file:.env[.properties]; JWT_SECRET_KEY must be at least 32 characters long for HS256):
```
   DB_URL=jdbc:postgresql://localhost:5432/employeeAPC2425
   DB_USER=postgres
   DB_PASSWORD=postgre
   JWT_SECRET_KEY=replace_this_with_a_long_and_secure_jwt_secret_key
   SPRING_PROFILES_ACTIVE=dev
```
3. **Start the database (PostgreSQL 15):**

```docker compose up -d```

4. **Run the application:**

```./mvnw spring-boot:run```

5. **Explore the API:**
Open http://localhost:8080/swagger-ui once the server is up.

> **Authentication note:** `V1__create_initial_schema.sql` creates empty tables with no seed data. To authenticate via `POST /auth/log-in`, first insert a role in `roles`, a user in `users` with a BCrypt-encoded password, and the corresponding entry in `users_roles`.

## Endpoints

### Authentication
| Method | Path | Description |
| :--- | :--- | :--- |
| `POST` | `/auth/log-in` | Authenticates credentials (`AuthLoginRequest`) and returns a JWT (`AuthResponse`). |

### Departments (`/api-rest/dept`)
| Method | Path | Description |
| :--- | :--- | :--- |
| `GET` | `/api-rest/dept` | Lists paginated departments (default page size: `5`). |
| `GET` | `/api-rest/dept/{id}` | Gets a department by ID. |
| `POST` | `/api-rest/dept` | Creates a new department. |
| `PUT` | `/api-rest/dept/{id}` | Updates a department by ID. |
| `DELETE` | `/api-rest/dept/{id}` | Soft-deletes a department. |

### Employees (`/api-rest/employees`)
| Method | Path | Description |
| :--- | :--- | :--- |
| `GET` | `/api-rest/employees` | Lists paginated employees (default page size: `5`). |
| `GET` | `/api-rest/employees/{id}` | Gets an employee by ID. |
| `GET` | `/api-rest/employees/unassigned` | Lists employees without an assigned project. |
| `POST` | `/api-rest/employees` | Creates a new employee. |
| `PUT` | `/api-rest/employees/{id}` | Updates an employee by ID. |
| `PATCH` | `/api-rest/employees/{id}/dept/{deptNo}` | Reassigns an employee to a department. |
| `PATCH` | `/api-rest/employees/{idEmpl}/project/{projId}` | Associates an employee with a project. |
| `DELETE` | `/api-rest/employees/{id}` | Soft-deletes an employee. |

### Projects (`/api-rest/projects`)
| Method | Path | Description |
| :--- | :--- | :--- |
| `GET` | `/api-rest/projects` | Lists paginated projects (default page size: `5`). |
| `GET` | `/api-rest/projects/{id}` | Gets a project by ID. |
| `POST` | `/api-rest/projects` | Creates a new project. |
| `PUT` | `/api-rest/projects/{id}` | Updates a project by ID. |
| `PATCH` | `/api-rest/projects/{id}` | Soft-deletes a project (`isActive = false`). |
| `PATCH` | `/api-rest/projects/{projectId}/employees/{employeeId}` | Assigns a project to an employee. |

## 🧪 Running Tests

Includes unit tests, web-layer tests (@WebMvcTest), and Testcontainers integration tests (AbstractIntegrationTest):

   ```./mvnw test ```

## 🗺️ Roadmap

- [x] **DTO Mapping with MapStruct** (`EmployeeMapper`, `ProjectMapper`)
- [x] **Spring Security 6 + JWT** (`POST /auth/log-in`, `JwtTokenValidator` filter)
- [x] **Domain & Transactional Rules** (soft delete, max 3 projects per employee, and active-entity checks)
- [x] **Base Integration Tests** (`ApplicationTests`, `DepartmentIntegrationTest` with Testcontainers)
- [ ] **Project Integration Tests** (`ProjectIntegrationTest` covering project limits and inactive entities)
- [ ] **Query Audit (N+1)** (inspect paginated queries with associations and optimize with `@EntityGraph` / `JOIN FETCH`)
- [ ] **Packaging & CI** (multi-stage `Dockerfile`, full `docker-compose` setup and GitHub Actions pipeline)

---
*Focus on **SOLID**, **Clean Code**, explicit transactions, and reproducible tests.*
