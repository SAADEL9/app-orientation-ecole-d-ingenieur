# Masari — Engineering school orientation platform

**Masari** is a full-stack web platform that helps Moroccan high-school graduates
(*bacheliers*) choose an engineering school and a major. It combines a guided
orientation questionnaire, a student profile with academic transcripts, and a
catalog of engineering schools and programs.

> Final-year project (PFA). Some modules are complete, others are scaffolding —
> see the status column in [Services](#services).

## Current status

- **Working modules:** authentication, school/program catalog, student profile
  and transcripts, orientation questionnaire storage, Angular frontend.
- **Partial/scaffold:** recommendation engine (submissions are stored but not
  scored), `tracking-service` (application skeleton only), `config-service`
  (not used by Compose).
- **Local Docker stack:** all active services start with
  `docker compose up -d --build`. Frontend build context excludes
  `node_modules`/`.angular`, backend images reuse a BuildKit Maven cache, and
  Eureka uses a healthcheck plus faster registry refresh (5 s clients, 1 s
  server cache).
- **CI/CD:** only `catalog-service` has a GitHub Actions workflow today. Full
  monorepo CI/CD and Azure deployment are planned in
  [AZURE_CICD_PLAN.md](AZURE_CICD_PLAN.md) (not implemented yet).

## Features

### Accounts and access (`auth-service`)
- Email/password registration and login, plus Google Sign-In.
- RSA-signed JWT access tokens (15 min) and rotating refresh tokens in an
  HttpOnly cookie (7 days).
- Roles `STUDENT` / `ADMIN`; admins can list users and change roles.
- Password reset by email with a single-use token (30 min). In development,
  Mailpit catches all outgoing mail.

### Orientation questionnaire (Angular)
- Five steps: academic profile, interests, constraints, goals, learning style.
- Validation, progress bar, summary, and autosave to `localStorage`.
- The page and the API require a signed-in user.
- On submit, answers are sent to `recommendation-service` and stored in
  PostgreSQL, linked to the user's account. School recommendations are not
  generated yet.

### Student profile and transcripts (`profile-service`)
- Personal and baccalaureate information for the logged-in student.
- Multiple transcripts (`relevés de notes`) with subjects, coefficients,
  continuous/regional/national evaluations, automatically computed averages,
  and an academic summary.
- Reference catalog of Moroccan baccalaureate tracks and subjects.

### School and program catalog (`catalog-service`)
- Public, paginated lists of engineering schools and programs with filters
  (status, city, program, tuition, entry level).
- Detailed school/program pages and comparison of 2–3 schools or programs.
- Angular catalogue at `/catalogue/ecoles` and `/catalogue/filieres`, with
  detail and comparison pages; the home page previews a few schools.
- OpenAPI/Swagger documentation.

### Scaffolding
- `recommendation-service` stores questionnaire submissions but does not yet
  compute recommendations.
- `tracking-service` only contains its Spring Boot application class. Student
  tracking is still a milestone.

## Architecture

```
Browser
  │
  ▼
Angular 18 SPA (nginx :80) ──/api/*──▶ API Gateway :8080
                                          │  Eureka :8761 (discovery)
          ┌───────────────┬───────────────┼────────────────┐
          ▼               ▼               ▼                ▼
    auth-service     catalog-service  profile-service  recommendation-service
       :8081             :8082            :8083             :8084
                                                       tracking-service :8085
          │               │               │
          └────── PostgreSQL :5432 (one database per service) ──────┘
```

The gateway strips the `/api` prefix and routes by service name through Eureka.
`auth-service` signs tokens and exposes its public keys at
`/.well-known/jwks.json`; `profile-service` validates tokens against that JWKS.
All data is isolated per service in its own PostgreSQL database.

## Services

| Module | Port | Database | Responsibility | Status |
|---|---|---|---|---|
| `frontend` | 80 | — | Angular 18 SPA served by nginx; proxies `/api` to the gateway | Active |
| `api-gateway` | 8080 | — | Spring Cloud Gateway MVC; routes `/api/{auth,catalog,profile,recommendation,tracking}` | Active |
| `auth-service` | 8081 | `auth_db` | Accounts, Google login, JWT/refresh tokens, roles, password reset | Active |
| `catalog-service` | 8082 | `catalog_db` | Schools, programs, filters, details, comparison | Active |
| `profile-service` | 8083 | `profile_db` | Student profile, transcripts, academic summary, bac catalog | Active |
| `recommendation-service` | 8084 | `recommendation_db` | Stores questionnaire submissions; recommendation engine pending | Partial |
| `tracking-service` | 8085 | `tracking_db` | Future student tracking / analytics | Scaffold |
| `eureka-service` | 8761 | — | Service discovery | Infrastructure |
| `config-service` | — | — | Centralized config scaffold; not started by Compose | Inactive |
| `postgres` | 5432 | all DBs | PostgreSQL 16 | Infrastructure |
| `mailpit` | 8025 (web), 1025 (SMTP) | — | Development mailbox | Infrastructure |

## Stack

- **Backend:** Java 21, Spring Boot 4.2, Spring Cloud 2026.0 (Gateway MVC,
  Eureka, Config), Spring Security OAuth2 Resource Server, Spring Data JPA /
  Hibernate, PostgreSQL 16, Lombok, springdoc-openapi, Maven wrapper per service.
- **Frontend:** Angular 18 with standalone components, Angular Material 18,
  RxJS, SCSS.
- **Tests:** JUnit 5, Mockito, AssertJ, Testcontainers; Karma + Jasmine.
- **Runtime:** Docker Compose, nginx, Mailpit.

## Repository layout

```
frontend/                      Angular application (Dockerfile + nginx.conf)
pfa-backend/
  api-gateway/                 Spring Cloud Gateway
  auth-service/                Auth, JWT, Google OAuth, password reset
  catalog-service/             Schools/programs catalog (see its README)
  profile-service/             Student profile and transcripts
  recommendation-service/      Questionnaire storage (recommendations pending)
  tracking-service/            Scaffold
  eureka-service/              Service registry
  config-service/              Config server scaffold (not used yet)
infra/postgres/init.sql        Creates the databases/users on first start
infra/postgres/seed-catalog.sql Idempotent fictional demo data for the catalog
docker-compose.yml             Full local stack
AZURE_CICD_PLAN.md             Azure CI/CD and deployment plan
TASKS_catalog_consultation.md  Specification of the catalog module (RF6–RF10)
graphify-out/                  Generated knowledge graph (do not edit by hand)
```

Each service is an independent Maven project; there is no shared parent build.

## Getting started (Docker)

Requirements: Docker + Docker Compose, and a `.env` file with a Google OAuth
client ID:

```bash
cp .env.example .env   # then set GOOGLE_CLIENT_ID
```

`auth-service` needs an RSA key pair. A local development pair can be generated
if `pfa-backend/auth-service/src/main/resources/certs/` is empty:

```bash
cd pfa-backend/auth-service
./generate-dev-keys.sh
cd ../..
```

Start the whole stack:

```bash
docker compose up -d --build
```

Builds are cached: `frontend/.dockerignore` keeps `node_modules` and `.angular`
out of the build context, and backend Dockerfiles use a BuildKit cache mount for
Maven dependencies. The first build still downloads dependencies and compiles
the Angular app.

| URL | What |
|---|---|
| http://localhost/ | Application |
| http://localhost:8080 | API Gateway |
| http://localhost:8025 | Mailpit (dev mailbox) |
| http://localhost:8761 | Eureka dashboard |
| http://localhost:8082/swagger-ui.html | Catalog API docs |
| http://localhost:8083/swagger-ui.html | Profile API docs |

After `catalog-service` has started once (so Hibernate creates the schema), load
the fictional demo catalog if needed:

```bash
docker compose exec -T postgres psql -U catalog -d catalog_db \
  < infra/postgres/seed-catalog.sql
```

Stop with `docker compose down` (add `-v` to also delete the database volume).

## Local development

### Infrastructure

```bash
docker compose up -d postgres mailpit eureka-service
```

PostgreSQL is then available on `localhost:5432`; `infra/postgres/init.sql` is
applied automatically on a fresh volume and creates every service database.

### Frontend

```bash
cd frontend
npm install
npm start        # http://localhost:4200, /api proxied to http://localhost:8080
```

For frontend work, use this dev server with hot reload instead of rebuilding the
Docker image. Rebuild the image only when you need the production-like build on
port 80.

### Backend

Start services in this order (each in its own terminal):

```bash
cd pfa-backend/eureka-service       && ./mvnw spring-boot:run   # :8761
cd pfa-backend/auth-service         && ./mvnw spring-boot:run   # :8081
cd pfa-backend/catalog-service      && ./mvnw spring-boot:run   # :8082
cd pfa-backend/profile-service      && ./mvnw spring-boot:run   # :8083
cd pfa-backend/api-gateway          && ./mvnw spring-boot:run   # :8080
```

`auth-service` also needs Mailpit (SMTP on `localhost:1025`) for reset emails.
`profile-service` reads JWTs from `AUTH_JWKS_URI` (default
`http://localhost:8081/.well-known/jwks.json`).

## Configuration

Docker Compose passes the main settings as environment variables; defaults live
in each service's `application.yml`.

| Setting | Where | Meaning |
|---|---|---|
| `GOOGLE_CLIENT_ID` | `.env`, Compose | Google OAuth client ID used by `auth-service` |
| `RSA_PUBLIC_KEY`, `RSA_PRIVATE_KEY` | auth config | Classpath locations of the signing keys |
| `APP_ACCESS_TOKEN_MINUTES`, `APP_REFRESH_TOKEN_DAYS` | auth config | Token lifetimes |
| `APP_COOKIE_SECURE` | auth config | Set `true` when served over HTTPS |
| `MAIL_HOST`, `MAIL_PORT`, `FRONTEND_URL` | auth config | Reset-email delivery and link target |
| `AUTH_JWKS_URI` | profile config | Where `profile-service` fetches the public keys |
| `SPRING_DATASOURCE_*` | Compose | Per-service database URL/credentials |

Development defaults (database passwords, `ddl-auto: update`, non-secure
cookies) are for local use only; production needs secrets, HTTPS, and proper
migrations.

For Google Sign-In, add `http://localhost` and `http://localhost:4200` to the
authorized JavaScript origins of the OAuth client.

## API overview

Everything goes through the gateway: `http://localhost:8080/api/...`

| Endpoint | Access | Purpose |
|---|---|---|
| `POST /api/auth/register`, `/login`, `/google` | Public | Create an account or sign in |
| `POST /api/auth/refresh`, `/logout` | Refresh cookie | Rotate or revoke sessions |
| `POST /api/auth/forgot-password`, `/reset-password` | Public | Password reset |
| `GET /api/auth/me` | Authenticated | Current user |
| `GET /api/auth/users`, `PATCH /api/auth/users/{id}/role` | `ADMIN` | Role management |
| `GET /api/catalog/ecoles`, `/ecoles/{id}`, `/ecoles/comparaison` | Public | School list, detail, comparison |
| `GET /api/catalog/filieres`, `/filieres/{id}`, `/filieres/comparaison` | Public | Program list, detail, comparison |
| `GET/PUT /api/profile`, `GET /api/profile/catalogue/filieres` | `STUDENT` | Student profile and bac catalog |
| `GET/PUT /api/profile/releves`, `GET /releves/resume`, note mutations | `STUDENT` | Transcripts and academic summary |
| `POST /api/recommendation/questionnaire` | Authenticated | Store questionnaire answers for the signed-in user |

Protected calls use `Authorization: Bearer <accessToken>`. Filter, pagination,
and comparison parameters for the catalog are documented in
`pfa-backend/catalog-service/README.md`.

## Tests

```bash
cd frontend && npm test                 # Karma + Jasmine (headless Chrome)
cd pfa-backend/auth-service && ./mvnw test
cd pfa-backend/catalog-service && ./mvnw verify   # Testcontainers: Docker required
cd pfa-backend/profile-service && ./mvnw test     # Testcontainers: Docker required
```

CI currently covers `catalog-service` only (`.github/workflows/catalog-service-ci.yml`):
`./mvnw verify`, JaCoCo report, and a Docker image build. The planned monorepo
CI and Azure CD pipeline are described in
[AZURE_CICD_PLAN.md](AZURE_CICD_PLAN.md).

### Password reset, end to end

1. Open http://localhost/login and click **Mot de passe oublié ?** (create an
   account first if needed).
2. Submit the account email; the response is always the same generic message.
3. Open http://localhost:8025, read **“Réinitialisation de votre mot de passe”**,
   and follow the link.
4. Choose a new password (8–72 characters) and log in with it.

The link is single-use and expires after 30 minutes; Google-only accounts have no
local password, so they receive no reset email.

## Deployment (Azure)

Target deployment is GitHub Actions → Azure Container Registry → one Linux VM
running Docker Compose behind Caddy (HTTPS). It is sized for the Azure for
Students $100 credit, using ACR Standard free for 12 months and a
`Standard_B2als_v2` VM with auto-shutdown. See
[AZURE_CICD_PLAN.md](AZURE_CICD_PLAN.md) for architecture, costs, workflow
design, required production changes, and setup steps.

**Not deployed yet** — production compose, TLS, secrets, and CI/CD workflows still
need to be implemented.

## Roadmap

- Generate school and program recommendations from the stored questionnaire
  answers, and let students review past submissions.
- Implement `tracking-service` for the student journey and analytics.
- Replace `ddl-auto: update` with Flyway migrations; harden production config.
- Extend CI to every module and implement the Azure CI/CD pipeline
  ([AZURE_CICD_PLAN.md](AZURE_CICD_PLAN.md)).

## Knowledge graph

`graphify-out/` contains a generated graph of the codebase. Use
`graphify query "<question>"`, `graphify path "<A>" "<B>"`, or
`graphify explain "<concept>"` for targeted exploration, and run
`graphify update .` after code changes. Do not edit generated graph files by
hand.
