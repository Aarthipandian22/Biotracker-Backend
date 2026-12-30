# BioTracker
[![CI](https://github.com/Aarthipandian22/biotracker-backend/actions/workflows/ci.yml/badge.svg)](https://github.com/Aarthipandian22/biotracker-backend/actions/workflows/ci.yml)
## 🚀 Live Demo
- **Live app:** https://biotracker-frontend.vercel.app
- **API docs (Swagger UI):** https://biotracker-backend.onrender.com/swagger-ui.html
- **Health check:** https://biotracker-backend.onrender.com/actuator/health

> ⏱️ Hosted on a free tier: if nobody has used it for 15 minutes it goes to sleep, so the **first request can take ~1 minute** to wake up. Uploaded PDFs are not kept after a restart; extracted results are stored permanently in the database.

**Try it:** register → login → click *Authorize* in Swagger and paste the token → upload a lab-report PDF at `POST /api/reports`.

**Deployed with:** Docker · Render (app) · TiDB Cloud (MySQL-compatible database) · GitHub Actions CI
A Spring Boot REST API for tracking personal health data. Users register, log in with JWT authentication, and record daily health entries (weight, blood sugar, blood pressure and more). Lab report upload, automatic value extraction and trend analysis are in progress.

## Tech stack
- Java 17, Spring Boot 4
- Spring Security with JWT (stateless) and BCrypt password hashing
- Spring Data JPA (Hibernate) with MySQL 8
- Flyway database migrations
- Bean Validation, global JSON error handling
- OpenAPI / Swagger UI (springdoc)
- Maven, Lombok

## Features
- [x] User registration and login (JWT)
- [x] Daily health entries: create, list (filter by type), delete, each user sees only their own data
- [x] Consistent JSON error responses
- [x] Interactive API docs at `/swagger-ui.html`
- [ ] Lab report upload (PDF / image) and text extraction
- [ ] Automatic flagging of abnormal values against reference ranges
- [ ] Trend API for a test over time
- [ ] Redis caching, tests, Docker, CI, deployment
- [ ] React frontend

## Run locally

### Prerequisites
- JDK 17
- MySQL 8 running on port 3306
- Maven (or use the IntelliJ Maven integration)

### 1. Create the database
```sql
CREATE DATABASE biotracker;
```

### 2. Set environment variables
| Variable | Meaning |
|---|---|
| `DB_USERNAME` | MySQL user (default `root`) |
| `DB_PASSWORD` | MySQL password |
| `JWT_SECRET` | Random text, at least 32 characters |

Windows (Command Prompt):
```
set DB_PASSWORD=your_password
set JWT_SECRET=a_long_random_text_with_at_least_32_characters
```

### 3. Start the app
```
mvnw spring-boot:run
```
Flyway creates all tables and loads the reference ranges on first start. The API runs at `http://localhost:8081`.

## API overview
Open **http://localhost:8081/swagger-ui.html** for the full interactive documentation.

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/api/auth/register` | No | Create an account, returns a JWT |
| POST | `/api/auth/login` | No | Log in, returns a JWT |
| GET | `/api/me` | Yes | Current user |
| POST | `/api/entries` | Yes | Add a daily entry |
| GET | `/api/entries?type=WEIGHT` | Yes | List your entries, optional type filter |
| DELETE | `/api/entries/{id}` | Yes | Delete one of your entries |

Send the token as `Authorization: Bearer <token>`.

## Project structure
```
controller  -> REST endpoints
service     -> business logic
repository  -> database access (Spring Data JPA)
entity      -> database tables
dto         -> request and response objects
security    -> JWT service and filter
config      -> security and OpenAPI configuration
exception   -> global error handling
```
## Run with Docker

Requires Docker Desktop.

```
copy .env.example .env      (then edit .env and set your own passwords)
docker compose up --build
```

- API: http://localhost:8082
- Swagger UI: http://localhost:8082/swagger-ui.html
- MySQL (optional, for a SQL client): localhost:3307

Stop with `Ctrl + C`, or run `docker compose down`. Add `-v` to also delete the database and uploaded files.

