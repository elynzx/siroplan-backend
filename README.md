<p align="center">
  <img src="https://raw.githubusercontent.com/elynzx/siroplan/main/src/assets/siro-idle.png" alt="Siro Plan logo" width="110"/>
</p>

<h1 align="center">Siro Plan Backend</h1>

<p align="center">
  RESTful API for <strong>Siro Plan</strong>, a project and task management web application.
  <br/>
  Powers project workspaces, Kanban task workflows, subtask checklists, input validation, and global exception handling.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white"/>
  <img src="https://img.shields.io/badge/Spring_Boot-3.x-6DB33F?style=flat-square&logo=springboot&logoColor=white"/>
  <img src="https://img.shields.io/badge/Spring_Data_JPA-Hibernate-59666C?style=flat-square&logo=hibernate&logoColor=white"/>
  <img src="https://img.shields.io/badge/MySQL-Enzonic_Cloud-4479A1?style=flat-square&logo=mysql&logoColor=white"/>
  <img src="https://img.shields.io/badge/Gradle-Build-02303A?style=flat-square&logo=gradle&logoColor=white"/>
  <img src="https://img.shields.io/badge/Deploy-Render-46E3B7?style=flat-square&logo=render&logoColor=black"/>
</p>

---

## Overview

**Siro Plan Backend** is a layered **Spring Boot REST API** that provides persistent storage and request validation for **Siro Plan**. It manages projects, Kanban tasks, and nested subtasks in a **MySQL** database (hosted on **Enzonic**) using `UUID` identifiers.

> **Live Deployment:** Backend hosted on **Render** (`https://siroplan-backend.onrender.com/api`) connected to **Enzonic MySQL**, with the frontend deployed on **Cloudflare Workers** ([siroplan.elynzx.workers.dev](https://siroplan.elynzx.workers.dev/)).

---

## Key Features

| Feature | Description |
| :--- | :--- |
| **Projects CRUD** | Create, list, rename, and delete projects (`/api/projects`) |
| **Kanban Tasks CRUD** | Manage tasks with priority, due date, assignee, and status (`/api/tasks`) |
| **SubTask Management** | Create, update, remove, and toggle subtasks (`orphanRemoval = true` and cascade persistence) |
| **Readable UUID Keys** | Primary keys persisted as `VARCHAR(36)` via `@JdbcTypeCode(SqlTypes.VARCHAR)` |
| **DTO & Builder Pattern** | Request/Response DTOs and Lombok `@Builder` separating persistence entities from API contracts |
| **Bean Validation** | Input validation (`@NotBlank`, `@NotNull`, `@Size`) with `@Valid` |
| **Global Error Handling** | `@RestControllerAdvice` returning `400 Bad Request` field errors and `404 Not Found` responses |
| **CORS Configuration** | Configured via `WebMvcConfigurer` for local development and `siroplan.elynzx.workers.dev` |

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | Java 21 (Eclipse Temurin) |
| **Framework** | Spring Boot 3 (Spring Web) |
| **Persistence / ORM** | Spring Data JPA + Hibernate 6 |
| **Database** | MySQL 8 (Hosted on **Enzonic**) |
| **Validation** | Jakarta Bean Validation (`spring-boot-starter-validation`) |
| **Boilerplate Reduction** | Project Lombok (`@Data`, `@Builder`, `@RequiredArgsConstructor`) |
| **Build & Deploy** | Gradle + Docker on **Render** |

---

## Getting Started

### Prerequisites

- **Java JDK** 21+
- **MySQL Server** 8.0+ (or an **Enzonic** MySQL instance)
- **Gradle** (or use the included `./gradlew` wrapper)

### 1. Clone the repository

```bash
git clone https://github.com/elynzx/siroplan-backend.git
cd siroplan-backend
```

### 2. Configure `application.properties` & Environment Variables

The project uses environment variables in `src/main/resources/application.properties` so credentials are never hardcoded in the repository:

```properties
spring.application.name=siroplan-backend
server.port=${PORT:8080}

spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# Uncomment locally when creating/updating tables
#spring.jpa.hibernate.ddl-auto=update
#spring.jpa.show-sql=true
```

Set the following environment variables in **IntelliJ IDEA** (Run Configuration) or in your **Render** service settings:

```env
DB_URL=jdbc:mysql://your_enzonic_or_local_host:3306/your_db_name
DB_USERNAME=your_db_username
DB_PASSWORD=your_db_password
```

### 3. Run the development server

```bash
./gradlew bootRun
```

The API will be available at `http://localhost:8080/api`.

---

## Project Structure

```text
com.siroplan.backend/
├── config/         # Global CORS configuration
├── controller/     # REST endpoints (/api/projects, /api/tasks)
├── dto/            # Request/Response DTOs & status payloads
├── exception/      # Global exception handler & custom exceptions
├── model/          # JPA entities (Project, Task, SubTask) & enums
├── repository/     # Spring Data JPA repositories
└── service/        # Business logic & DTO mapping
```

---

## API Endpoints

Base URL: `https://siroplan-backend.onrender.com/api`

### Projects (`/api/projects`)

| Method | Endpoint | Success Status | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/projects` | `200 OK` | List all projects |
| `GET` | `/api/projects/{id}` | `200 OK` | Get a single project by UUID |
| `POST` | `/api/projects` | `201 Created` | Create a new project (`@Valid ProjectRequestDTO`) |
| `PUT` | `/api/projects/{id}` | `200 OK` | Update project title (`@Valid ProjectRequestDTO`) |
| `DELETE` | `/api/projects/{id}` | `204 No Content` | Delete a project and its tasks in cascade |

### Tasks & SubTasks (`/api/tasks`)

| Method | Endpoint | Success Status | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/tasks` | `200 OK` | List all tasks (or filter with `?projectId={uuid}`) |
| `GET` | `/api/tasks/{id}` | `200 OK` | Get a single task with its subtasks |
| `POST` | `/api/tasks` | `201 Created` | Create a new task with optional subtasks (`@Valid TaskRequestDTO`) |
| `PUT` | `/api/tasks/{id}` | `200 OK` | Update task fields and synchronize subtasks (`@Valid TaskRequestDTO`) |
| `PATCH` | `/api/tasks/{id}/status` | `200 OK` | Update only the Kanban status column (`@Valid TaskStatusUpdateDTO`) |
| `PATCH` | `/api/tasks/subtasks/{subTaskId}/toggle` | `200 OK` | Toggle a subtask's `completed` boolean state |
| `DELETE` | `/api/tasks/{id}` | `204 No Content` | Delete a task and its subtasks |

---

## Error Responses

| HTTP Status | Trigger | Response Body Example |
| :--- | :--- | :--- |
| `400 Bad Request` | `@Valid` constraint violation (`MethodArgumentNotValidException`) | `{ "title": "Project title is required" }` |
| `404 Not Found` | Resource UUID not found (`ResourceNotFoundException`) | `"Project not found with id: ..."` |

---

## Deployment

Deployed on **Render** with a multi-stage **Eclipse Temurin 21 + Gradle** Docker container.

| Resource | URL |
| :--- | :--- |
| **Live API (Render)** | `https://siroplan-backend.onrender.com/api` |
| **Projects Endpoint** | `https://siroplan-backend.onrender.com/api/projects` |
| **Tasks Endpoint** | `https://siroplan-backend.onrender.com/api/tasks` |
| **Frontend App (Cloudflare)** | `https://siroplan.elynzx.workers.dev/` |
| **Frontend Repository** | `https://github.com/elynzx/siroplan` |

---

## License

Developed as a full-stack deliverable project. Open for educational use.

<p align="center">Built with ♡ by <a href="https://github.com/elynzx">@elynzx</a> · <a href="https://linkedin.com/in/evelynpascual">LinkedIn</a></p>
