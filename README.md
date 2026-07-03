# TaskFlow — Full-Stack Task Management System

A production-style task management application built with **Spring Boot** (Java 17) and **React** (Vite).
Features JWT authentication, per-user task management, filtering, statistics, Swagger API docs,
and Docker deployment with MySQL.

> Great resume project: demonstrates REST API design, layered architecture, security (JWT + BCrypt),
> a modern React SPA, and DevOps (Docker Compose).

---

## ✨ Features

- 🔐 **JWT Authentication** — register/login with BCrypt-hashed passwords and stateless tokens
- ✅ **Task CRUD** — create, read, update, delete tasks (scoped per user)
- 🎯 **Status & Priority** — `TODO` / `IN_PROGRESS` / `DONE` and `LOW` / `MEDIUM` / `HIGH`
- 🔎 **Filtering & Pagination** — filter tasks by status, server-side pagination
- 📊 **Dashboard Stats** — live counts by status
- 📅 **Due dates** with overdue highlighting
- 📖 **Swagger / OpenAPI** interactive docs
- 🐳 **Docker Compose** — one command to run backend + MySQL
- ⚡ Runs instantly with an in-memory **H2** database (zero setup) for local dev

---

## 🏗 Architecture

```
task-manager/
├── backend/                 # Spring Boot REST API
│   └── src/main/java/com/taskmanager/
│       ├── config/          # Security, CORS, OpenAPI, seed data
│       ├── controller/      # REST endpoints (Auth, Tasks)
│       ├── dto/             # Request/response records
│       ├── entity/          # JPA entities (User, Task)
│       ├── exception/       # Global exception handling
│       ├── repository/      # Spring Data JPA repositories
│       ├── security/        # JWT service + filter + UserDetails
│       └── service/         # Business logic
├── frontend/                # React + Vite SPA
│   └── src/
│       ├── components/       # StatsBar, TaskCard, TaskForm
│       ├── context/          # AuthContext
│       ├── pages/            # Login, Register, Dashboard
│       └── services/         # Axios API client
└── docker-compose.yml       # MySQL + backend
```

**Tech stack:** Java 17, Spring Boot 3.3, Spring Security, Spring Data JPA, JJWT, MySQL/H2,
springdoc-openapi, React 18, React Router, Axios, Vite.

---

## 🚀 Quick Start

### Prerequisites
- Java 17+  (you have OpenJDK 25 ✓)
- Node.js 18+
- Maven — a local copy was downloaded to `tools/apache-maven-3.9.9/` during setup
  (or install Maven globally and use `mvn`)

### 1. Run the backend (H2, zero setup)

```bash
cd backend
# Using the bundled Maven:
../tools/apache-maven-3.9.9/bin/mvn spring-boot:run
# (or if Maven is on your PATH):  mvn spring-boot:run
```

Backend starts on **http://localhost:8080**
- Swagger UI: http://localhost:8080/swagger-ui.html
- H2 console: http://localhost:8080/h2-console  (JDBC URL: `jdbc:h2:mem:taskdb`, user `sa`)

**Demo account** is seeded automatically: **`demo`** / **`password123`**

### 2. Run the frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend runs on **http://localhost:5173** and proxies `/api` to the backend.

---

## 🐳 Run with Docker + MySQL

```bash
docker compose up --build
```

This starts MySQL and the backend (with the `mysql` Spring profile) on port 8080.
Then run the frontend separately with `npm run dev`.

---

## 📡 API Endpoints

| Method | Endpoint             | Description                | Auth |
|--------|----------------------|----------------------------|------|
| POST   | `/api/auth/register` | Register a new user        | ❌   |
| POST   | `/api/auth/login`    | Login, returns JWT         | ❌   |
| GET    | `/api/tasks`         | List tasks (paged, filter) | ✅   |
| GET    | `/api/tasks/stats`   | Task counts by status      | ✅   |
| GET    | `/api/tasks/{id}`    | Get one task               | ✅   |
| POST   | `/api/tasks`         | Create a task              | ✅   |
| PUT    | `/api/tasks/{id}`    | Update a task              | ✅   |
| DELETE | `/api/tasks/{id}`    | Delete a task              | ✅   |

Authenticated requests must send: `Authorization: Bearer <token>`

Example:
```bash
# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"demo","password":"password123"}'

# Create a task (replace TOKEN)
curl -X POST http://localhost:8080/api/tasks \
  -H "Authorization: Bearer TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"title":"Ship the app","priority":"HIGH","status":"TODO"}'
```

---

## 📝 Resume Bullet Points (copy & adapt)

- Built a **full-stack task management application** using **Spring Boot 3** and **React 18**, implementing
  secure **JWT authentication** with BCrypt password hashing and stateless, role-based authorization.
- Designed a **RESTful API** with layered architecture (controller/service/repository), DTO mapping,
  bean validation, pagination, and centralized exception handling; documented with **OpenAPI/Swagger**.
- Developed a responsive **React SPA** with protected routes, context-based auth state, Axios interceptors,
  and a dashboard featuring live statistics, filtering, and CRUD via modals.
- **Containerized** the application with a multi-stage **Dockerfile** and **Docker Compose**, provisioning a
  **MySQL** database and enabling one-command deployment.

---

## 🔒 Security Notes

- Passwords are hashed with **BCrypt**; never stored in plaintext.
- JWT secret is configurable via the `APP_JWT_SECRET` environment variable — **change it in production**.
- Tasks are strictly scoped to the authenticated user (no cross-user access).

---

## 🧭 Next Steps / Ideas

- Add unit & integration tests (JUnit 5 + MockMvc / Testcontainers)
- Add refresh tokens and logout token invalidation
- Add drag-and-drop Kanban board
- Deploy to a cloud provider with CI/CD (GitHub Actions / Jenkins)
```
