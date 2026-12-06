# PFA — Run the project

Full stack: Angular frontend → API gateway → Auth service → Postgres.

## One command (Docker)

```bash
docker compose up -d --build
```

This builds and starts all five services:

| Service | Local URL |
|---------|-----------|
| Frontend (Angular + nginx) | http://localhost/ |
| API Gateway | http://localhost:8080 |
| Auth service | http://localhost:8081 |
| Postgres | localhost:5432 |
| Mailpit (dev mailbox) | http://localhost:8025 |

Open **http://localhost/** to use the app.

## Test password reset (US04)

The reset flow works end to end through the UI. Mailpit catches every outgoing
email, so nothing is sent outside your machine.

1. Open http://localhost/login and click **Mot de passe oublié ?**.
   (If you do not have an account yet, create one at http://localhost/register.)
2. Enter the account email and submit. The page always shows the same generic
   message, whether or not the account exists.
3. Open http://localhost:8025, open the email
   **“Réinitialisation de votre mot de passe”** and click the link.
4. Choose a new password (8 to 72 characters), then log in with it.

The link is single-use and expires after 30 minutes (`app.reset-token-minutes`).
Reusing it returns `400 Invalid or expired reset link`. Google-only accounts do
not receive a reset email because they have no local password.

### Same flow with curl

```bash
# 1. create a local account (skip if you already have one)
curl -s -X POST http://localhost:8080/api/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"email":"reset@test.local","password":"oldpassword123","name":"Reset Test"}'

# 2. request the reset link (always HTTP 200, no token needed)
curl -s -X POST http://localhost:8080/api/auth/forgot-password \
  -H 'Content-Type: application/json' \
  -d '{"email":"reset@test.local"}'
```

Open http://localhost:8025 and copy the `token` value from the email link, then:

```bash
# 3. set the new password
curl -s -X POST http://localhost:8080/api/auth/reset-password \
  -H 'Content-Type: application/json' \
  -d '{"token":"PASTE_TOKEN_HERE","newPassword":"newpassword456"}'

# 4. log in with the new password (expect 200; old password gives 401)
curl -s -o /dev/null -w '%{http_code}\n' -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"reset@test.local","password":"newpassword456"}'
```

After a successful reset, the old refresh cookie is rejected, so other sessions
must log in again.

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

auth-service needs a running Postgres on `localhost:5432` (use the `postgres` service from compose, or run Postgres locally with `POSTGRES_USER=postgres`, `POSTGRES_PASSWORD=postgres`, and create user `auth` / database `auth_db` via `infra/postgres/init.sql`). For password reset emails locally, also start Mailpit:

```bash
docker compose up -d postgres mailpit
```

Mailpit then listens on `localhost:1025` (SMTP) and http://localhost:8025 (web UI).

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

- `pfa-backend/auth-service` — registration, login, Google OAuth, JWT + refresh tokens, roles, password reset
- `pfa-backend/api-gateway` — thin reverse proxy forwarding `/api/auth/**` to auth-service
- `frontend` — Angular 18 app served by nginx in production
- `infra/postgres/init.sql` — creates `auth` user and `auth_db` database
- `graphify-out/` — generated knowledge graph (do not edit by hand)
