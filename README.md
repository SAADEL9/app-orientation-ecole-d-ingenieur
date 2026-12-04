# PFA — Run the project

Full stack: Angular frontend → API gateway → Auth service → Postgres.

## One command (Docker)

```bash
docker compose up -d
```

This builds and starts all four services:

| Service | Local URL |
|---------|-----------|
| Frontend (Angular + nginx) | http://localhost/ |
| API Gateway | http://localhost:8080 |
| Auth service | http://localhost:8081 |
| Postgres | localhost:5432 |

Open **http://localhost/** to use the app.

Stop everything:

```bash
docker compose down
```

### Requirements

- [Docker](https://docs.docker.com/get-docker/) + [Docker Compose](https://docs.docker.com/compose/install/)
- `GOOGLE_CLIENT_ID` must be set in `.env` at the project root (already present). You can override it in `docker-compose.yml` via `${GOOGLE_CLIENT_ID}`.

## Without Docker (local development)

### Backend (per microservice)

Each service is a Spring Boot app (Java 21, Maven wrapper):

```bash
cd pfa-backend/auth-service
./mvnw spring-boot:run   # port 8081
```

```bash
cd pfa-backend/api-gateway
./mvnw spring-boot:run   # port 8080
```

auth-service needs a running Postgres on `localhost:5432` (use the `postgres` service from compose, or run Postgres locally with `POSTGRES_USER=postgres`, `POSTGRES_PASSWORD=postgres`, and create user `auth` / database `auth_db` via `infra/postgres/init.sql`).

### Frontend

```bash
cd frontend
npm install
npm start   # http://localhost:4200, proxies /api to http://localhost:8080
```

## Tests

Backend unit tests (JUnit 5 + Mockito + AssertJ) per module:

```bash
cd pfa-backend/auth-service
./mvnw test
```

## Project layout

- `pfa-backend/auth-service` — registration, login, Google OAuth, JWT + refresh tokens
- `pfa-backend/api-gateway` — thin reverse proxy forwarding `/api/auth/**` to auth-service
- `frontend` — Angular 18 app served by nginx in production
- `infra/postgres/init.sql` — creates `auth` user and `auth_db` database
- `graphify-out/` — generated knowledge graph (do not edit by hand)
