# Masari — Engineering school orientation platform

**Masari** is a full-stack web platform that helps Moroccan high-school graduates
(*bacheliers*) choose an engineering school and a major. It combines a guided
orientation questionnaire, a student profile with academic transcripts, and a
catalog of engineering schools and programs.

> Final-year project (PFA). Some modules are complete, others are scaffolding —
> see the status column in [Services](#services).

## Features

### Accounts and access (`auth-service`)
- Email/password registration and login, plus Google Sign-In.
- RSA-signed JWT access tokens (15 min) and rotating refresh tokens in an
  HttpOnly cookie (7 days).
- Roles `STUDENT` / `ADMIN`. Admins can search, filter, paginate and inspect
  accounts, change roles, activate/deactivate accounts, manage the catalog
  (schools, programs, offerings, admission criteria) and view aggregated
  statistics. Account creation stays on `/register` (or Google) and accounts
  are never deleted from the admin area; the last active admin and the
  signed-in admin's own role/status are protected by server-side safeguards.
- Password reset by email with a single-use token (30 min). In development,
  Mailpit catches all outgoing mail.

### Orientation questionnaire (Angular)
- Five steps: academic profile, interests, constraints, goals, learning style.
- Validation, progress bar, summary, and autosave to `localStorage`.
- The page and the API require a signed-in `STUDENT`; an `ADMIN` is redirected to `/admin`.
- On submit, answers are sent to `recommendation-service` and stored in
  PostgreSQL, linked to the user's account.
- After submit, the student is redirected to `/recommandations`, which ranks
  programs, shows access conditions and attention points, and lets them adjust
  score weights with a live preview.

### Recommendations (`recommendation-service`)
- Deterministic scoring engine: five weighted axes (academic fit, domain
  affinity, constraints, career goal, work-study) with normalized weights and
  French explanations for every score.
- Personalized ranking of all programs, paginated, with attention points and
  access conditions (threshold, key subjects, entrance exam, tuition).
- Saved weights per account (`GET/PUT /recommendation/ponderation`) and a
  stateless preview endpoint (`POST /recommendation/recommandations/apercu`).
- Graceful fallback to the declared average when `profile-service` is
  unavailable; explicit `503` when the catalog is unavailable.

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

### AI orientation coach (`coach-ia`)
- FastAPI RAG service that indexes admin-managed PDF, Markdown and text documents
  into Qdrant and answers student questions in French with retrieved sources.
- BGE-M3 embeddings and Ollama generation by default; OpenRouter can be selected
  for answer generation with a server-side API key.
- Streams answers over SSE, applies relevance thresholds and prompt-injection
  protections, and can call `recommendation-service` for personalized results.
- Full setup and API details: [`pfa-backend/coach-ia/README.md`](pfa-backend/coach-ia/README.md).

### Administration (`/admin`, `ADMIN` role)
- Angular admin area guarded by `adminGuard`, with tabs **Utilisateurs**,
  **Catalogue** (Écoles / Filières) and **Statistiques**.
- Users: debounced search (300 ms), role filter, 10-per-page pagination, user
  detail, role change and activation/deactivation with inline confirmation;
  controls for the signed-in account are disabled and server safeguards return
  `AUTO_MODIFICATION_INTERDITE` / `DERNIER_ADMIN_ACTIF` when needed.
- Catalog: create/edit/delete schools, programs (filières), offerings
  (formations) and admission criteria. Deletion is blocked with `409` while
  children exist; removing a criterion is allowed.
- Statistics dashboard at `/admin/statistiques`: aggregated counters from each
  service (users, catalog, questionnaire activity) loaded independently, with
  per-block loading/error states and a retry button when one service is down.
  Only counters are exposed, never personal data or submission details.

### Scaffolding
- `tracking-service` only contains its Spring Boot application class. Student
  tracking is still a milestone.
- `config-service` is a scaffold and is not started by Docker Compose.

## Architecture

```mermaid
flowchart LR
    Browser --> Frontend[Angular SPA / nginx]
    Frontend --> Gateway[API Gateway]
    Frontend --> Coach[Coach IA / FastAPI]
    Gateway --> Eureka[Eureka discovery]
    Gateway --> Auth[Auth service]
    Gateway --> Catalog[Catalog service]
    Gateway --> Profile[Profile service]
    Gateway --> Recommend[Recommendation service]
    Gateway --> Tracking[Tracking scaffold]
    Auth --> DB[(PostgreSQL)]
    Catalog --> DB
    Profile --> DB
    Recommend --> DB
    Tracking --> DB
    Coach --> Qdrant[(Qdrant vector store)]
    Coach --> LLM[Ollama or OpenRouter]
    Prometheus[Prometheus] -. scrape .-> Auth
    Prometheus -. scrape .-> Catalog
    Prometheus -. scrape .-> Profile
    Prometheus -. scrape .-> Recommend
    Prometheus -. scrape .-> Coach
    Grafana[Grafana dashboard] --> Prometheus
```

The API gateway strips the `/api` prefix and discovers Spring services through
Eureka. In production, Caddy terminates HTTPS and routes the coach and gateway
APIs; locally, nginx serves the SPA and proxies API calls. `auth-service` signs
tokens and exposes its public key set at `/.well-known/jwks.json`; protected
services validate access tokens against that JWKS. Each Spring domain service
uses its own database in the shared PostgreSQL server. The coach stores document
vectors in Qdrant and uses the selected LLM for generation.

Prometheus scrapes application metrics on the private production Compose
network. Grafana is bound to the VM loopback address and is reached through an
SSH tunnel; see [DEVOPS.md](DEVOPS.md).

## Services

| Module | Port | Database | Responsibility | Status |
|---|---|---|---|---|
| `frontend` | 80 | — | Angular 18 SPA served by nginx; proxies `/api` to the gateway | Active |
| `api-gateway` | 8080 | — | Spring Cloud Gateway MVC; routes `/api/{auth,catalog,profile,recommendation,tracking}` | Active |
| `auth-service` | 8081 | `auth_db` | Accounts, Google login, JWT/refresh tokens, roles, password reset | Active |
| `catalog-service` | 8082 | `catalog_db` | Schools, programs, filters, details, comparison | Active |
| `profile-service` | 8083 | `profile_db` | Student profile, transcripts, academic summary, bac catalog | Active |
| `recommendation-service` | 8084 | `recommendation_db` | Questionnaire storage, weighted program ranking, attention points, weight preview | Active |
| `tracking-service` | 8085 | `tracking_db` | Future student tracking / analytics | Scaffold |
| `coach-ia` | 8086 | — | FastAPI RAG coach, document ingestion and SSE chat | Active |
| `qdrant` | 6333 | `qdrant_storage` volume | Vector store for coach documents | Infrastructure |
| `eureka-service` | 8761 | — | Service discovery | Infrastructure |
| `config-service` | — | — | Centralized config scaffold; not started by Compose | Inactive |
| `postgres` | 5432 | all DBs | PostgreSQL 16 | Infrastructure |
| `mailpit` | 8025 (web), 1025 (SMTP) | — | Development mailbox | Infrastructure |
| `prometheus` | Internal | `prometheus_data` volume | Production metrics collection, 15-day retention | Production monitoring |
| `grafana` | `127.0.0.1:3000` | `grafana_data` volume | Provisioned application dashboard | Production monitoring |

## Stack

- **Backend:** Java 21, Spring Boot 4.2, Spring Cloud 2026.0 (Gateway MVC,
  Eureka, Config), Spring Security OAuth2 Resource Server, Spring Data JPA /
  Hibernate, Micrometer/Prometheus, PostgreSQL 16, Lombok, springdoc-openapi,
  Maven wrapper per service.
- **AI coach:** Python 3.12, FastAPI, LlamaIndex, Qdrant, Ollama embeddings and
  generation, optional OpenRouter generation.
- **Frontend:** Angular 18 with standalone components, Angular Material 18,
  RxJS, SCSS.
- **Tests:** JUnit 5, Mockito, AssertJ, Testcontainers; Karma + Jasmine.
- **Runtime and monitoring:** Docker Compose, nginx, Caddy in production,
  Mailpit, Prometheus and Grafana.

## Repository layout

```
frontend/                      Angular application (Dockerfile + nginx.conf)
pfa-backend/
  api-gateway/                 Spring Cloud Gateway
  auth-service/                Auth, JWT, Google OAuth, password reset
  catalog-service/             Schools/programs catalog (see its README)
  profile-service/             Student profile and transcripts
  recommendation-service/      Questionnaire, scoring and recommendations (see its README)
  coach-ia/                    FastAPI retrieval-augmented orientation coach
  tracking-service/            Scaffold
  eureka-service/              Service registry
  config-service/              Config server scaffold (not used yet)
infra/postgres/init.sql        Creates the databases/users on first start
infra/postgres/seed-catalog.sql Idempotent fictional demo data for the catalog
deploy/                        Production Compose, Caddy, deployment scripts and monitoring config
DEVOPS.md                      CI/CD, Azure deployment, security and monitoring guide
e2e/                           End-to-end admin tests through the gateway (see its README)
docker-compose.yml             Full local stack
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

| URL | What |
|---|---|
| http://localhost/ | Application |
| http://localhost:8080 | API Gateway |
| http://localhost:8025 | Mailpit (dev mailbox) |
| http://localhost:8761 | Eureka dashboard |
| http://localhost:8082/swagger-ui.html | Catalog API docs |
| http://localhost:8083/swagger-ui.html | Profile API docs |
| http://localhost:8084/swagger-ui.html | Recommendation API docs |
| http://localhost:8086/docs | Coach IA API docs |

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
cd pfa-backend/recommendation-service && ./mvnw spring-boot:run # :8084
cd pfa-backend/api-gateway          && ./mvnw spring-boot:run   # :8080
```

`auth-service` also needs Mailpit (SMTP on `localhost:1025`) for reset emails.
`profile-service` reads JWTs from `AUTH_JWKS_URI` (default
`http://localhost:8081/.well-known/jwks.json`).

The local Compose stack starts Coach IA and Qdrant too. To get real coach
answers, start Ollama on the host and install the configured embedding and chat
models, or configure `LLM_PROVIDER=openrouter` and `OPENROUTER_API_KEY` in
`pfa-backend/coach-ia/.env`. See the coach README for the full setup; the API
health and docs pages can load even if an LLM is not configured.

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
| `AUTH_JWKS_URI` | auth/catalog/profile/recommendation config | Where resource servers fetch the JWKS public keys |
| `SPRING_DATASOURCE_*` | Compose | Per-service database URL/credentials |
| `LLM_PROVIDER`, `OPENROUTER_API_KEY`, `OLLAMA_*` | coach IA `.env` / Compose | Select and configure coach generation and embeddings |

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
| `GET /api/auth/users?recherche=&role=&page=&size=` | `ADMIN` | Paginated, searchable, role-filtered user list |
| `GET /api/auth/users/{id}` | `ADMIN` | User detail |
| `PATCH /api/auth/users/{id}/role`, `PATCH /api/auth/users/{id}/statut` | `ADMIN` | Change role, activate/deactivate an account |
| `GET /api/auth/statistiques` | `ADMIN` | Aggregated user counters (roles, active/disabled, new 7/30 days) |
| `GET /api/catalog/ecoles`, `/ecoles/{id}`, `/ecoles/comparaison` | Public | School list, detail, comparison |
| `GET /api/catalog/filieres`, `/filieres/{id}`, `/filieres/comparaison` | Public | Program list, detail, comparison |
| `POST/PUT/DELETE /api/catalog/admin/ecoles...` | `ADMIN` | Create/edit/delete schools |
| `POST/PUT/DELETE /api/catalog/admin/filieres...` | `ADMIN` | Create/edit/delete programs |
| `POST/PUT/DELETE /api/catalog/admin/formations...` | `ADMIN` | Create/edit/delete offerings and admission criteria |
| `GET /api/catalog/admin/statistiques` | `ADMIN` | Aggregated catalog counters and city/domain breakdowns |
| `GET/PUT /api/profile`, `GET /api/profile/catalogue/filieres` | `STUDENT` | Student profile and bac catalog |
| `GET/PUT /api/profile/releves`, `GET /releves/resume`, note mutations | `STUDENT` | Transcripts and academic summary |
| `POST /api/recommendation/questionnaire` | `STUDENT` | Store questionnaire answers for the signed-in user |
| `GET /api/recommendation/questionnaire/derniere` | `STUDENT` | Last questionnaire submission metadata |
| `GET /api/recommendation/recommandations?page=&size=` | `STUDENT` | Paginated ranked programs with weights, criteria, attention points and access conditions |
| `POST /api/recommendation/recommandations/apercu?page=&size=` | `STUDENT` | Same ranking with weights from the request body, without saving |
| `GET /api/recommendation/ponderation` | Authenticated | Saved weights (defaults 30/25/20/15/10 if none) |
| `PUT /api/recommendation/ponderation` | Authenticated | Save the five weights for the account |
| `GET /api/recommendation/admin/statistiques` | `ADMIN` | Aggregated questionnaire activity and saved-weight counters |

Protected calls use `Authorization: Bearer <accessToken>`. Filter, pagination,
and comparison parameters for the catalog are documented in
`pfa-backend/catalog-service/README.md`.

## Administration

The administration area is available for the `ADMIN` role only. All admin routes
are Angular-guarded on the frontend and `@PreAuthorize("hasRole('ADMIN')")`
protected on the services; `/catalog/admin/**` additionally requires `ADMIN` at
the HTTP security layer. Requests without a token return `401`, `STUDENT`
tokens receive `403`. The two spaces are separate: `/mon-profil`, `/questionnaire` and
`/recommandations` are student-only (`studentGuard` on the frontend,
`hasRole('STUDENT')` in `profile-service` and `recommendation-service`), and an
`ADMIN` visiting them is redirected to `/admin`; `/admin/**` is admin-only
(`adminGuard`, `hasRole('ADMIN')`). Both roles keep the public home/catalog and
`/profile`. After login, admins land on `/admin`; the navbar hides student links
for admins. Errors use `ProblemDetail` (RFC 9457) with a `code`
extension (`PARAMETRE_INVALIDE`, `IDENTIFIANT_INVALIDE`, `CORPS_INVALIDE`,
`RESSOURCE_INTROUVABLE`, `ECOLE_NON_VIDE`, `FILIERE_NON_VIDE`,
`CRITERE_INTROUVABLE`, `DOMAINE_INVALIDE`, `DOMAINE_DUPLIQUE`,
`MATIERE_DUPLIQUEE`, `MATIERE_INVALIDE`, `AUTO_MODIFICATION_INTERDITE`,
`DERNIER_ADMIN_ACTIF`, `COMPTE_DESACTIVE`).

| Screen | Route | Purpose |
|---|---|---|
| Utilisateurs | `/admin/utilisateurs` | Search/filter/paginate users; change role; activate/deactivate account |
| Catalogue — Écoles | `/admin/catalogue/ecoles` | List, create, edit, delete schools |
| Catalogue — Filières | `/admin/catalogue/filieres` | List, create, edit, delete programs; offerings and admission criteria on `/admin/catalogue/filieres/:id` |
| Statistiques | `/admin/statistiques` | Aggregated users, catalog and questionnaire activity dashboard |

Backend details and `curl` examples are in
`pfa-backend/auth-service/README.md`, `pfa-backend/catalog-service/README.md`
and `pfa-backend/recommendation-service/README.md`.

## Recommendations

Everything goes through the gateway (`http://localhost:8080`); the service
itself listens on `:8084` under `/recommendation`.

### Weights

The score combines five integer weights between `0` and `100`:

| Key | Axis | Default |
|---|---|---|
| `academique` | Academic fit (average vs. threshold, key subjects) | 30 |
| `domaine` | Domain affinity | 25 |
| `contraintes` | Constraints (city, budget, school type) | 20 |
| `objectifs` | Career goal | 15 |
| `alternance` | Work-study preference | 10 |

Weights are never used raw: they are normalized to effective weights summing to
100 (`poids / total × 100`, rounded half-up to 4 decimals). A zero sum falls
back to the defaults. `PUT /api/recommendation/ponderation` is idempotent (one
row per account); `POST /api/recommendation/recommandations/apercu` never reads
or writes saved weights.

### Questionnaire contract (version 2)

`POST /api/recommendation/questionnaire` expects a flat `answers` object using
stable codes (see `pfa-backend/recommendation-service/README.md` for the full
code lists). The submission is stored with its contract version; the latest
submission is used for scoring.

### Response shape

`GET /api/recommendation/recommandations` returns one item per program (the
best-scoring program offering is kept), with globally assigned ranks before
pagination, score `0–100`, per-criterion contributions and French explanations,
points of attention with severities (`BLOQUANT`, `ATTENTION`, `INFO`), access
conditions, effective weights and the list of non-evaluable criteria.

### Error codes

Errors use `ProblemDetail` (RFC 9457) with an extension `code` and, when
relevant, a `champs` map of field-level messages.

| HTTP | Code | When |
|---|---|---|
| 400 | `QUESTIONNAIRE_INVALIDE` | Missing field, out-of-range value, unknown code, malformed JSON |
| 400 | `PONDERATION_INVALIDE` | Poids absent, outside 0–100, wrong type, malformed JSON |
| 400 | `PAGINATION_INVALIDE` | `page < 0`, non-integer page/size, `size` outside 1–50 |
| 400 | `PARAMETRE_INVALIDE` | Invalid non-pagination query parameter |
| 404 | `QUESTIONNAIRE_ABSENT` | No questionnaire submitted for the account |
| 503 | `CATALOGUE_INDISPONIBLE` | The catalog reference endpoint is unreachable |

The precise formulas, contract codes and configuration are documented in
`pfa-backend/recommendation-service/README.md`.

## Tests

```bash
(cd frontend && npm test)                                  # Karma + Jasmine (headless Chrome)
(cd pfa-backend/auth-service && ./mvnw test)
(cd pfa-backend/catalog-service && ./mvnw verify)           # Testcontainers: Docker required
(cd pfa-backend/profile-service && ./mvnw test)             # Testcontainers: Docker required
(cd pfa-backend/recommendation-service && ./mvnw test)
(cd pfa-backend/coach-ia && python -m pytest)
```

CI (`.github/workflows/ci.yml`) discovers every backend module and the Angular
frontend, plus the Python coach service. It runs Maven `verify`, coach IA
`pytest`, Angular unit tests and a production build. CI/CD, ZAP, Trivy and Azure
deployment details are in [DEVOPS.md](DEVOPS.md).

### End-to-end administration (stack requise)

Avec la stack Docker démarrée (`docker compose up -d --build`), le scénario E2E
admin vérifie via la gateway les contrôles d'accès, les utilisateurs, le CRUD
catalogue, les garde-fous, les statistiques et le catalogue public. Il crée puis
nettoie ses propres comptes et données :

```bash
python3 e2e/admin_e2e.py
```

Détails, options et mise à jour : `e2e/README.md`.

### Password reset, end to end

1. Open http://localhost/login and click **Mot de passe oublié ?** (create an
   account first if needed).
2. Submit the account email; the response is always the same generic message.
3. Open http://localhost:8025, read **“Réinitialisation de votre mot de passe”**,
   and follow the link.
4. Choose a new password (8–72 characters) and log in with it.

The link is single-use and expires after 30 minutes; Google-only accounts have no
local password, so they receive no reset email.

## Roadmap

- Let students review past questionnaire submissions in the UI.
- Implement `tracking-service` for the student journey and analytics.
- Replace `ddl-auto: update` with Flyway migrations; harden production config.

## Knowledge graph

`graphify-out/` contains a generated graph of the codebase. Use
`graphify query "<question>"`, `graphify path "<A>" "<B>"`, or
`graphify explain "<concept>"` for targeted exploration, and run
`graphify update .` after code changes. Do not edit generated graph files by
hand.
