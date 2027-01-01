# Masari: CI/CD and security pipeline

Status: **implemented on `feature/devops`** (January 2027). This document records
the design decisions; the workflows in `.github/workflows/` and
`AZURE_TERRAFORM_DEPLOY.md` are the implementation source of truth.
Sections below retain the original design review for history; where they differ
from the live workflows, follow the workflow files and runbook.

## 1. Decisions

| Topic | Choice | Why |
|---|---|---|
| Registry | GitHub Container Registry (GHCR) | No extra Azure login, and the student ACR free tier was not confirmed. The repo is public, so public packages are free; check package visibility. |
| CI | One workflow, on pull requests and pushes to `main`, `develop`, and topic branches | Same checks for everyone, including the DevOps branch. |
| Deploy | Automatic after successful CI on `main`, plus manual redeploy for a SHA with successful main CI | VM starts on demand; Azure OIDC trust is scoped to the `main` branch. |
| Image tags | Full Git SHA only, never `latest` | Rollback means redeploying an older SHA. |
| Actions | **Pinned to commit SHAs**, updated by Dependabot | Workflow code stays fixed to reviewed revisions. |
| Tools | Downloaded with a pinned version **and SHA-256 check** | A tampered binary fails the build. |
| Environments | Deployments are restricted to `main`; no GitHub deployment environment or staging environment | Budget: a second VM would use the credit. |
| Backups | `pg_dumpall` before every deploy, last 5 kept | A rollback does not undo database migrations. |
| Monitoring | Prometheus scrapes internal service metrics; Grafana is loopback-only | Useful dashboards without opening a public monitoring port. |

## 2. How it runs

```
pull request / push to main
 ├─ secrets (gitleaks)           ─┐
 ├─ workflow-security (zizmor)    │
 ├─ sast (Semgrep)                │
 ├─ dependencies (OSV-Scanner)    ├─ all must pass
 ├─ docker-config (hadolint,      │
 │    compose rules)              │
 ├─ test-java / angular / python ─┘
 └─ images: build → Trivy scan → (main only) push to GHCR with SBOM + provenance
          └─ ci-ok  (the single check to require in branch protection)
               └─ main push only → reusable Deploy workflow

Deploy (CI success on main): start VM → copy files → backup DB → pull → up --wait
   → smoke + security checks → automatic rollback on failure

DAST (PR, main, weekly + manual): start the stack on a runner → OWASP ZAP baseline scan
```

Folders are detected automatically: `pom.xml`, `angular.json`, `requirements.txt`,
`pyproject.toml` and `Dockerfile`. One image is built per folder with a Dockerfile. The image name
is the folder name, except the Angular app, which is always `frontend`. In
production compose the image names are `${IMAGE_PREFIX}-<name>:<sha>`.

Repo-specific detection rules:

- Exclude the stray root `pfa-backend/pom.xml` module (its `contextLoads` test
  fails with no datasource) and `config-service` (exists, not deployed by the
  production compose) from CI matrices and Dependabot.
- The deployed images are the seven Spring services (`api-gateway`,
  `auth-service`, `catalog-service`, `profile-service`, `recommendation-service`,
  `tracking-service`, `eureka-service`), `coach-ia`, and `frontend`.
- Delete the old `.github/workflows/catalog-service-ci.yml`: it uses unpinned
  `@v4` actions (zizmor will fail) and duplicates catalog CI.

## 3. Security tests

| Check | Catches | Tool | Blocks the build? |
|---|---|---|---|
| Authorization tests (your code, section 7) | Student A reading student B's data, missing 401/403, forged or expired JWTs, open admin routes | Spring MockMvc | Yes |
| Secret scan | Keys and passwords in Git history | gitleaks | Yes |
| Workflow audit | Unpinned actions, script injection, excessive permissions | zizmor | Yes (medium and above) |
| SAST | Injection, XSS, unsafe patterns in Java, TypeScript, Python | Semgrep | Yes (ERROR severity) |
| Dependency scan | Known vulnerabilities in Maven, npm, pip packages | OSV-Scanner | Yes (CVSS 7 or higher) |
| Dockerfile lint | Root user, bad practices | hadolint | Yes (warning and above) |
| Compose rules | Any published port other than Caddy, any `build:` in production | `jq` on `compose config` | Yes |
| Image scan | Critical OS or library vulnerabilities that already have a fix | Trivy | Yes |
| Post-deploy checks | HTTPS redirect, security headers, anonymous access refused, database and Eureka ports closed | `smoke-test.sh` | Yes (triggers rollback) |
| DAST | Weak headers, exposed endpoints, cookie flags on the running app | OWASP ZAP baseline | No, report only at first |

Also on by default: SBOM and provenance on every pushed image, read-only default
token permissions, and no credentials left in checked-out repos.

## 4. Files to add when implementing

The contents below already include the repo-specific fixes. Do not add the files
until this plan is approved for implementation.

### 4.1 `.github/workflows/ci.yml`

Key adaptations from the original draft:

- `detect` excludes the root `pfa-backend` module and `config-service`.
- `test-java` starts a throwaway PostgreSQL from `infra/postgres/init.sql` for
  `auth-service`, `recommendation-service` and `tracking-service` (their context
  tests connect to `localhost:5432`), and generates development RSA keys for
  `auth-service` tests (`private.pem` is gitignored).
- `images.needs` includes `workflow-security` and `docker-config`, so images are
  not published when either gate fails.
- OSV-Scanner is invoked once; the jq check is kept as-is until validated against
  real `osv.json` output.

```yaml
name: CI

on:
  pull_request:
  push:
    branches: [main, develop]

permissions:
  contents: read

concurrency:
  group: ci-${{ github.ref }}
  cancel-in-progress: ${{ github.event_name == 'pull_request' }}

jobs:
  # ---------------------------------------------------------------- discovery
  detect:
    runs-on: ubuntu-latest
    outputs:
      java: ${{ steps.find.outputs.java }}
      angular: ${{ steps.find.outputs.angular }}
      python: ${{ steps.find.outputs.python }}
      docker: ${{ steps.find.outputs.docker }}
    steps:
      - uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1
        with:
          persist-credentials: false
      - id: find
        run: |
          find_dirs() {
            find . -mindepth 2 -name "$1" \
              -not -path '*/node_modules/*' -not -path '*/.*' \
              -not -path './pfa-backend/pom.xml' \
              -not -path './pfa-backend/config-service/*' \
              -printf '%h\n' \
              | sed 's|^\./||' | sort -u
          }
          to_json() { jq -R . | jq -sc .; }
          # One image per folder with a Dockerfile; the Angular app is always named "frontend".
          docker=$(find_dirs Dockerfile | while read -r d; do
            if [ -f "$d/angular.json" ]; then n=frontend; else n=$(basename "$d" | tr '[:upper:]' '[:lower:]'); fi
            jq -nc --arg dir "$d" --arg name "$n" '{dir:$dir,name:$name}'
          done | jq -sc .)
          {
            echo "java=$(find_dirs pom.xml | to_json)"
            echo "angular=$(find_dirs angular.json | to_json)"
            echo "python=$(find_dirs requirements.txt | to_json)"
            echo "docker=${docker:-[]}"
          } >> "$GITHUB_OUTPUT"

  # ----------------------------------------------------------- security gates
  secrets:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1
        with:
          fetch-depth: 0
          persist-credentials: false
      - name: Install gitleaks
        run: .github/scripts/install-tool.sh https://github.com/gitleaks/gitleaks/releases/download/v8.30.0/gitleaks_8.30.0_linux_x64.tar.gz 79a3ab579b53f71efd634f3aaf7e04a0fa0cf206b7ed434638d1547a2470a66e gitleaks
      - name: Scan Git history for secrets
        run: gitleaks git --redact --no-banner --verbose .

  workflow-security:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1
        with:
          persist-credentials: false
      - uses: actions/setup-python@6d4fd22b20465ccc0f7354476588e8df7c9ca0e0 # v7.1.0
        with:
          python-version: '3.12'
      - name: Audit workflows (unpinned actions, script injection, excess permissions)
        run: |
          pip install zizmor==1.33.1
          zizmor --min-severity medium .github/workflows

  sast:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1
        with:
          persist-credentials: false
      - uses: actions/setup-python@6d4fd22b20465ccc0f7354476588e8df7c9ca0e0 # v7.1.0
        with:
          python-version: '3.12'
      - name: Semgrep (blocks on ERROR severity)
        run: |
          pip install semgrep==1.190.0
          semgrep scan --config p/default --config p/owasp-top-ten --severity ERROR --error --metrics=off .

  dependencies:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1
        with:
          persist-credentials: false
      - name: Install OSV-Scanner
        run: .github/scripts/install-tool.sh https://github.com/google/osv-scanner/releases/download/v2.7.1/osv-scanner_linux_amd64 fb7dab19a8bd9bbe5c3189f09d4b7ee1820c9553a23bac202648a56efd2f6ee8 osv-scanner
      - name: Scan Maven, npm and pip lockfiles (blocks on CVSS >= 7)
        run: |
          osv-scanner scan source --recursive --format json --output osv.json . || true
          count=$(jq '[.results[]?.packages[]?.groups[]? | select((.max_severity // "0" | tonumber) >= 7)] | length' osv.json)
          echo "High/critical vulnerability groups: $count"
          test "$count" -eq 0

  docker-config:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1
        with:
          persist-credentials: false
      - name: Install hadolint
        run: .github/scripts/install-tool.sh https://github.com/hadolint/hadolint/releases/download/v2.16.1/hadolint-linux-x86_64 a61d39d96e6567f80066a978f37374116392ebae7024f1e09130eb1c96402244 hadolint
      - name: Lint Dockerfiles
        run: |
          find . -name Dockerfile -not -path '*/node_modules/*' -print0 \
            | xargs -0 -r hadolint --failure-threshold warning --ignore DL3008 --ignore DL3018
      - name: Production compose is valid and exposes only Caddy
        run: |
          export IMAGE_TAG=ci
          docker compose --env-file deploy/.env.example -f deploy/docker-compose.prod.yml config --format json > compose.json
          jq -e '[.services | to_entries[] | select(.key != "caddy" and ((.value.ports // []) | length > 0))] | length == 0' compose.json
          jq -e '[.services[] | select(.build)] | length == 0' compose.json

  # --------------------------------------------------------------------- tests
  test-java:
    needs: detect
    if: needs.detect.outputs.java != '[]'
    runs-on: ubuntu-latest
    strategy:
      fail-fast: false
      matrix:
        dir: ${{ fromJSON(needs.detect.outputs.java) }}
    steps:
      - uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1
        with:
          persist-credentials: false
      - uses: actions/setup-java@d1374f8ac74474200d16ef8ecee22c7ae7a51880 # v6.3.0
        with:
          distribution: temurin
          java-version: '21'
          cache: maven
      - name: Start Postgres for tests that use localhost:5432
        if: matrix.dir == 'pfa-backend/auth-service' || matrix.dir == 'pfa-backend/recommendation-service' || matrix.dir == 'pfa-backend/tracking-service'
        run: |
          docker run -d --name pg-test -p 5432:5432 \
            -e POSTGRES_PASSWORD=postgres \
            -v "$PWD/infra/postgres/init.sql:/docker-entrypoint-initdb.d/init.sql:ro" \
            postgres:16
          for i in $(seq 1 30); do
            if docker exec pg-test pg_isready -h 127.0.0.1 -U postgres >/dev/null 2>&1 \
               && docker exec pg-test psql -U auth -d auth_db -c 'select 1' >/dev/null 2>&1; then
              exit 0
            fi
            sleep 2
          done
          docker logs pg-test
          exit 1
      - name: Generate development RSA keys for auth-service tests
        if: matrix.dir == 'pfa-backend/auth-service'
        run: bash pfa-backend/auth-service/generate-dev-keys.sh
      - name: Test (Docker is available, so Testcontainers works)
        env:
          DIR: ${{ matrix.dir }}
        run: mvn -B -ntp -f "$DIR/pom.xml" verify
      - name: Keep reports when tests fail
        if: failure()
        uses: actions/upload-artifact@cf430e030ddbb5b0abf93d22962f4752f3646cd9 # v7.0.2
        with:
          name: reports-${{ strategy.job-index }}
          path: '**/target/surefire-reports'
          if-no-files-found: ignore

  test-angular:
    needs: detect
    if: needs.detect.outputs.angular != '[]'
    runs-on: ubuntu-latest
    strategy:
      fail-fast: false
      matrix:
        dir: ${{ fromJSON(needs.detect.outputs.angular) }}
    defaults:
      run:
        working-directory: ${{ matrix.dir }}
    steps:
      - uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1
        with:
          persist-credentials: false
      - uses: actions/setup-node@8fccf151e3ba8038c300f83b40c8fd1e94f9c5ce # v7.2.0
        with:
          node-version: '24'
          cache: npm
          cache-dependency-path: ${{ matrix.dir }}/package-lock.json
      - run: npm ci
      - name: Unit tests
        run: |
          if grep -q '"karma"' package.json; then
            npm test -- --watch=false --browsers=ChromeHeadlessNoSandbox
          else
            npm test -- --watch=false
          fi
      - run: npm run build

  test-python:
    needs: detect
    if: needs.detect.outputs.python != '[]'
    runs-on: ubuntu-latest
    strategy:
      fail-fast: false
      matrix:
        dir: ${{ fromJSON(needs.detect.outputs.python) }}
    defaults:
      run:
        working-directory: ${{ matrix.dir }}
    steps:
      - uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1
        with:
          persist-credentials: false
      - uses: actions/setup-python@6d4fd22b20465ccc0f7354476588e8df7c9ca0e0 # v7.1.0
        with:
          python-version: '3.12'
      - run: pip install -r requirements.txt pytest
      - run: python -m pytest

  # ------------------------------------------------------------------- images
  images:
    needs: [detect, test-java, test-angular, test-python, secrets, workflow-security, dependencies, sast, docker-config]
    if: ${{ !failure() && !cancelled() && needs.detect.outputs.docker != '[]' }}
    runs-on: ubuntu-latest
    permissions:
      contents: read
      packages: write
    strategy:
      fail-fast: false
      matrix:
        image: ${{ fromJSON(needs.detect.outputs.docker) }}
    steps:
      - uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1
        with:
          persist-credentials: false
      - id: meta
        env:
          NAME: ${{ matrix.image.name }}
        run: echo "image=ghcr.io/${GITHUB_REPOSITORY,,}-${NAME}:${GITHUB_SHA}" >> "$GITHUB_OUTPUT"
      - uses: docker/setup-buildx-action@f87e5991a6d7451dcb8d9637bfbc97413f497069 # v4.4.1
      - name: Build (kept local for scanning)
        uses: docker/build-push-action@c3c9e263c25d99ce0380d002d59b67737d91b0dc # v7.4.0
        with:
          context: ${{ matrix.image.dir }}
          load: true
          tags: ${{ steps.meta.outputs.image }}
          cache-from: type=gha,scope=${{ matrix.image.name }}
          cache-to: type=gha,mode=max,scope=${{ matrix.image.name }}
      - name: Scan image (blocks on critical vulnerabilities that have a fix)
        env:
          IMAGE: ${{ steps.meta.outputs.image }}
        run: |
          .github/scripts/install-tool.sh https://github.com/aquasecurity/trivy/releases/download/v0.77.0/trivy_0.77.0_Linux-64bit.tar.gz c9504e6ff8184b91e8e7266c84ad8538f76347f1e5488e07cb083855883cd9a6 trivy
          trivy image --scanners vuln --severity CRITICAL --ignore-unfixed --exit-code 1 "$IMAGE"
      - name: Log in to GHCR
        if: github.event_name == 'push' && github.ref == 'refs/heads/main'
        uses: docker/login-action@8aa5831fb8d48d8f76594c7ddde61ae58019f550 # v4.8.0
        with:
          registry: ghcr.io
          username: ${{ github.actor }}
          password: ${{ secrets.GITHUB_TOKEN }}
      - name: Push (main only) with SBOM and provenance
        if: github.event_name == 'push' && github.ref == 'refs/heads/main'
        uses: docker/build-push-action@c3c9e263c25d99ce0380d002d59b67737d91b0dc # v7.4.0
        with:
          context: ${{ matrix.image.dir }}
          push: true
          tags: ${{ steps.meta.outputs.image }}
          labels: org.opencontainers.image.source=https://github.com/${{ github.repository }}
          sbom: true
          provenance: mode=max
          cache-from: type=gha,scope=${{ matrix.image.name }}

  # One required check for branch protection.
  ci-ok:
    if: always()
    needs: [detect, secrets, workflow-security, sast, dependencies, docker-config, test-java, test-angular, test-python, images]
    runs-on: ubuntu-latest
    steps:
      - if: contains(needs.*.result, 'failure') || contains(needs.*.result, 'cancelled')
        run: exit 1
```

### 4.2 `.github/workflows/deploy.yml`

```yaml
name: Deploy (manual)

on:
  workflow_dispatch:
    inputs:
      image_tag:
        description: 'Full commit SHA of a build on main. Older SHA = rollback.'
        required: true
        type: string
      start_vm:
        description: 'Start the Azure VM first'
        type: boolean
        default: true
      stop_vm_after:
        description: 'Deallocate the VM when finished (saves credit)'
        type: boolean
        default: false

permissions:
  contents: read

concurrency:
  group: deploy-production
  cancel-in-progress: false

jobs:
  deploy:
    if: github.ref == 'refs/heads/main'
    runs-on: ubuntu-latest
    permissions:
      contents: read
      packages: read
      id-token: write
    env:
      TAG: ${{ inputs.image_tag }}
      VM_HOST: ${{ vars.VM_HOST }}
      VM_USER: ${{ secrets.VM_USER }}
      DOMAIN: ${{ vars.DOMAIN }}
    steps:
      - name: Validate tag
        run: '[[ "$TAG" =~ ^[0-9a-f]{40}$ ]] || { echo "image_tag must be a full 40-character commit SHA"; exit 1; }'

      # Deploy files are taken from the commit being deployed, so compose and images always match.
      - uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1
        with:
          ref: ${{ inputs.image_tag }}
          persist-credentials: false

      - name: Azure login
        if: inputs.start_vm || inputs.stop_vm_after
        uses: azure/login@a641126d1b8aa4d1fa005f4f92df94a3a4c4c906 # v3.1.0
        with:
          client-id: ${{ secrets.AZURE_CLIENT_ID }}
          tenant-id: ${{ secrets.AZURE_TENANT_ID }}
          subscription-id: ${{ secrets.AZURE_SUBSCRIPTION_ID }}

      - name: Start VM
        if: inputs.start_vm
        env:
          RG: ${{ vars.AZURE_RESOURCE_GROUP }}
          VM: ${{ vars.AZURE_VM_NAME }}
        run: az vm start --resource-group "$RG" --name "$VM"

      - name: Configure SSH
        env:
          SSH_KEY: ${{ secrets.VM_SSH_KEY }}
          KNOWN_HOSTS: ${{ secrets.VM_SSH_KNOWN_HOSTS }}
        run: |
          install -m 700 -d ~/.ssh
          printf '%s\n' "$SSH_KEY" > ~/.ssh/id_ed25519
          chmod 600 ~/.ssh/id_ed25519
          printf '%s\n' "$KNOWN_HOSTS" > ~/.ssh/known_hosts
          for i in $(seq 1 30); do
            ssh -o ConnectTimeout=5 -o StrictHostKeyChecking=yes "$VM_USER@$VM_HOST" true && exit 0
            echo "Waiting for SSH ($i/30)..."; sleep 10
          done
          echo "VM unreachable"; exit 1

      - name: Copy deploy files
        run: |
          scp deploy/docker-compose.prod.yml deploy/Caddyfile deploy/remote-deploy.sh "$VM_USER@$VM_HOST:/opt/masari/"

      - name: Deploy
        env:
          GHCR_TOKEN: ${{ secrets.GITHUB_TOKEN }}
        run: |
          # shellcheck disable=SC2029  # TAG and GITHUB_ACTOR are meant to expand locally
          printf '%s\n' "$GHCR_TOKEN" | ssh "$VM_USER@$VM_HOST" \
            "GHCR_USER='$GITHUB_ACTOR' IMAGE_TAG='$TAG' bash /opt/masari/remote-deploy.sh deploy"

      - name: Smoke and security checks
        id: smoke
        run: bash deploy/smoke-test.sh "$DOMAIN" "$VM_HOST"

      - name: Roll back after failed checks
        if: failure() && steps.smoke.outcome == 'failure'
        run: ssh "$VM_USER@$VM_HOST" "bash /opt/masari/remote-deploy.sh rollback"

      - name: Deallocate VM
        if: always() && inputs.stop_vm_after
        env:
          RG: ${{ vars.AZURE_RESOURCE_GROUP }}
          VM: ${{ vars.AZURE_VM_NAME }}
        run: az vm deallocate --resource-group "$RG" --name "$VM"
```

### 4.3 `.github/workflows/dast.yml`

Adaptations: generate dev RSA keys where `auth-service` expects them, and target
the frontend (`http://localhost`, nginx proxies `/api`) instead of the gateway
directly.

```yaml
name: DAST (OWASP ZAP)

on:
  schedule:
    - cron: '0 3 * * 1'   # Mondays 03:00 UTC
  workflow_dispatch:

permissions:
  contents: read

jobs:
  zap:
    runs-on: ubuntu-latest
    timeout-minutes: 45
    env:
      COMPOSE_FILE: ${{ vars.DAST_COMPOSE_FILE || 'docker-compose.yml' }}
      TARGET: ${{ vars.ZAP_TARGET || 'http://localhost' }}
    steps:
      - uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1
        with:
          persist-credentials: false

      # auth-service expects classpath:certs/private.pem; the repo only tracks public.pem.
      - name: Generate throwaway development keys
        run: bash pfa-backend/auth-service/generate-dev-keys.sh

      - name: Start the stack
        run: docker compose -f "$COMPOSE_FILE" up -d --build --wait --wait-timeout 600

      - name: ZAP baseline scan (passive, safe)
        run: |
          mkdir -p zap && chmod 777 zap
          docker run --rm --network host -v "$PWD/zap:/zap/wrk:rw" ghcr.io/zaproxy/zaproxy:2.17.0 \
            zap-baseline.py -t "$TARGET" -r baseline.html -I

      - name: ZAP API scan from OpenAPI (optional)
        if: vars.ZAP_OPENAPI_URL != ''
        env:
          OPENAPI_URL: ${{ vars.ZAP_OPENAPI_URL }}
        run: |
          docker run --rm --network host -v "$PWD/zap:/zap/wrk:rw" ghcr.io/zaproxy/zaproxy:2.17.0 \
            zap-api-scan.py -t "$OPENAPI_URL" -f openapi -r api.html -I

      - name: Show logs on failure
        if: failure()
        run: docker compose -f "$COMPOSE_FILE" logs --tail=100

      - uses: actions/upload-artifact@cf430e030ddbb5b0abf93d22962f4752f3646cd9 # v7.0.2
        if: always()
        with:
          name: zap-reports
          path: zap/
          if-no-files-found: ignore
```

### 4.4 `.github/scripts/install-tool.sh`

```bash
#!/usr/bin/env bash
# Download a release binary and refuse to install it unless its SHA-256 matches.
# Usage: install-tool.sh <url> <sha256> <binary-name>
set -euo pipefail
url=$1 sha=$2 bin=$3
tmp=$(mktemp -d)
curl -fsSL --retry 3 -o "$tmp/dl" "$url"
echo "$sha  $tmp/dl" | sha256sum -c -
case "$url" in
  *.tar.gz) tar -xzf "$tmp/dl" -C "$tmp" "$bin"; sudo install -m 0755 "$tmp/$bin" "/usr/local/bin/$bin" ;;
  *)        sudo install -m 0755 "$tmp/dl" "/usr/local/bin/$bin" ;;
esac
```

### 4.5 `.github/dependabot.yml`

The live Dependabot configuration checks GitHub Actions, Docker images in
production Compose, and Coach IA Python dependencies. OSV-Scanner covers Maven,
npm, and pip vulnerability checks in CI.

```yaml
version: 2
updates:
  - package-ecosystem: github-actions
    directory: /
    schedule: { interval: weekly }
    groups:
      actions: { patterns: ['*'] }
  - package-ecosystem: maven
    directory: /pfa-backend/api-gateway
    schedule: { interval: weekly }
  - package-ecosystem: maven
    directory: /pfa-backend/auth-service
    schedule: { interval: weekly }
  - package-ecosystem: maven
    directory: /pfa-backend/catalog-service
    schedule: { interval: weekly }
  - package-ecosystem: maven
    directory: /pfa-backend/profile-service
    schedule: { interval: weekly }
  - package-ecosystem: maven
    directory: /pfa-backend/recommendation-service
    schedule: { interval: weekly }
  - package-ecosystem: maven
    directory: /pfa-backend/tracking-service
    schedule: { interval: weekly }
  - package-ecosystem: maven
    directory: /pfa-backend/eureka-service
    schedule: { interval: weekly }
  - package-ecosystem: npm
    directory: /frontend
    schedule: { interval: weekly }
  - package-ecosystem: docker
    directory: /frontend
    schedule: { interval: weekly }
  - package-ecosystem: docker
    directory: /pfa-backend/api-gateway
    schedule: { interval: weekly }
  - package-ecosystem: docker
    directory: /pfa-backend/auth-service
    schedule: { interval: weekly }
  - package-ecosystem: docker
    directory: /pfa-backend/catalog-service
    schedule: { interval: weekly }
  - package-ecosystem: docker
    directory: /pfa-backend/profile-service
    schedule: { interval: weekly }
  - package-ecosystem: docker
    directory: /pfa-backend/recommendation-service
    schedule: { interval: weekly }
  - package-ecosystem: docker
    directory: /pfa-backend/tracking-service
    schedule: { interval: weekly }
  - package-ecosystem: docker
    directory: /pfa-backend/eureka-service
    schedule: { interval: weekly }
```

### 4.6 `deploy/docker-compose.prod.yml`

Fixes versus the original draft:

- `auth-service` mounts **both** production keys and sets `RSA_PRIVATE_KEY` /
  `RSA_PUBLIC_KEY` to the mounted files. The committed dev `public.pem` must not
  be used with a new production private key.
- `AUTH_JWKS_URI` is set for all Java services (needed by profile and
  recommendation).
- SMTP settings moved from `tracking-service` (which does not send mail) to
  `auth-service` (password reset).
- Database names match the repo (`auth_db`, `catalog_db`, `profile_db`,
  `recommendation_db`, `tracking_db`).

```yaml
# Production stack. Only Caddy publishes ports (CI fails if anything else does).
x-common: &common
  restart: unless-stopped
  security_opt: ["no-new-privileges:true"]
  logging:
    driver: json-file
    options: { max-size: "10m", max-file: "3" }

x-java-env: &java-env
  JAVA_TOOL_OPTIONS: "-XX:MaxRAMPercentage=75"
  SPRING_PROFILES_ACTIVE: prod
  EUREKA_CLIENT_SERVICEURL_DEFAULTZONE: http://eureka-service:8761/eureka
  AUTH_JWKS_URI: http://auth-service:8081/.well-known/jwks.json
  APP_COOKIE_SECURE: "true"
  FRONTEND_URL: ${FRONTEND_URL:?}

services:
  caddy:
    <<: *common
    image: caddy:2
    ports: ["80:80", "443:443"]
    environment:
      DOMAIN: ${DOMAIN:?}
    volumes:
      - ./Caddyfile:/etc/caddy/Caddyfile:ro
      - caddy_data:/data
      - caddy_config:/config
    depends_on: [frontend, api-gateway]

  frontend:
    <<: *common
    image: ${IMAGE_PREFIX:?}-frontend:${IMAGE_TAG:?}
    mem_limit: 64m

  postgres:
    <<: *common
    image: postgres:17
    environment:
      POSTGRES_USER: ${DB_USER:?}
      POSTGRES_PASSWORD: ${DB_PASSWORD:?}
    volumes: ["pgdata:/var/lib/postgresql/data"]
    mem_limit: 384m
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U $${POSTGRES_USER}"]
      interval: 10s
      timeout: 5s
      retries: 10

  eureka-service:
    <<: *common
    image: ${IMAGE_PREFIX:?}-eureka-service:${IMAGE_TAG:?}
    mem_limit: 384m
    environment: *java-env

  api-gateway:
    <<: *common
    image: ${IMAGE_PREFIX:?}-api-gateway:${IMAGE_TAG:?}
    mem_limit: 384m
    environment: *java-env
    depends_on: [eureka-service]

  auth-service:
    <<: *common
    image: ${IMAGE_PREFIX:?}-auth-service:${IMAGE_TAG:?}
    mem_limit: 384m
    environment:
      <<: *java-env
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/auth_db
      SPRING_DATASOURCE_USERNAME: ${DB_USER:?}
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD:?}
      GOOGLE_CLIENT_ID: ${GOOGLE_CLIENT_ID:-}
      RSA_PRIVATE_KEY: file:/run/secrets/jwt-private.pem
      RSA_PUBLIC_KEY: file:/run/secrets/jwt-public.pem
      SPRING_MAIL_HOST: ${SMTP_HOST:-}
      SPRING_MAIL_PORT: ${SMTP_PORT:-587}
      SPRING_MAIL_USERNAME: ${SMTP_USER:-}
      SPRING_MAIL_PASSWORD: ${SMTP_PASSWORD:-}
      SPRING_MAIL_PROPERTIES_MAIL_SMTP_AUTH: "true"
      SPRING_MAIL_PROPERTIES_MAIL_SMTP_STARTTLS_ENABLE: "true"
      APP_MAIL_FROM: ${MAIL_FROM:-no-reply@masari.local}
    volumes:
      - ./secrets/jwt-private.pem:/run/secrets/jwt-private.pem:ro
      - ./secrets/jwt-public.pem:/run/secrets/jwt-public.pem:ro
    depends_on:
      postgres: { condition: service_healthy }
      eureka-service: { condition: service_started }

  catalog-service:
    <<: *common
    image: ${IMAGE_PREFIX:?}-catalog-service:${IMAGE_TAG:?}
    mem_limit: 384m
    environment:
      <<: *java-env
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/catalog_db
      SPRING_DATASOURCE_USERNAME: ${DB_USER:?}
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD:?}
    depends_on:
      postgres: { condition: service_healthy }

  profile-service:
    <<: *common
    image: ${IMAGE_PREFIX:?}-profile-service:${IMAGE_TAG:?}
    mem_limit: 384m
    environment:
      <<: *java-env
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/profile_db
      SPRING_DATASOURCE_USERNAME: ${DB_USER:?}
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD:?}
    depends_on:
      postgres: { condition: service_healthy }

  recommendation-service:
    <<: *common
    image: ${IMAGE_PREFIX:?}-recommendation-service:${IMAGE_TAG:?}
    mem_limit: 384m
    environment:
      <<: *java-env
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/recommendation_db
      SPRING_DATASOURCE_USERNAME: ${DB_USER:?}
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD:?}
    depends_on:
      postgres: { condition: service_healthy }

  tracking-service:
    <<: *common
    image: ${IMAGE_PREFIX:?}-tracking-service:${IMAGE_TAG:?}
    mem_limit: 384m
    environment:
      <<: *java-env
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/tracking_db
      SPRING_DATASOURCE_USERNAME: ${DB_USER:?}
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD:?}
    depends_on:
      postgres: { condition: service_healthy }

volumes:
  pgdata:
  caddy_data:
  caddy_config:
```

### 4.7 `deploy/Caddyfile`

```text
{$DOMAIN} {
	encode zstd gzip

	header {
		Strict-Transport-Security "max-age=31536000; includeSubDomains"
		X-Content-Type-Options "nosniff"
		X-Frame-Options "DENY"
		Referrer-Policy "strict-origin-when-cross-origin"
		Permissions-Policy "geolocation=(), camera=(), microphone=()"
		-Server
		# Add a Content-Security-Policy once you know what the Angular app loads
		# (start with Content-Security-Policy-Report-Only to avoid breaking it).
	}

	handle /api/* {
		reverse_proxy api-gateway:8080
	}

	handle {
		reverse_proxy frontend:8080
	}
}
```

### 4.8 `deploy/.env.example`

```bash
# Copy to /opt/masari/.env on the VM (chmod 600). Real values never go in Git.
DOMAIN=masari.example.com
IMAGE_PREFIX=ghcr.io/your-user/your-repo
DB_USER=masari
DB_PASSWORD=change-me
FRONTEND_URL=https://masari.example.com
GOOGLE_CLIENT_ID=
SMTP_HOST=
SMTP_PORT=587
SMTP_USER=
SMTP_PASSWORD=
MAIL_FROM=no-reply@masari.example.com
```

### 4.9 `deploy/remote-deploy.sh`

```bash
#!/usr/bin/env bash
# Runs ON THE VM from /opt/masari.  Usage: remote-deploy.sh deploy | rollback
# deploy:   reads the registry token from stdin; needs GHCR_USER and IMAGE_TAG in the environment.
# rollback: puts the previously deployed tag back (images are still on disk).
set -Eeuo pipefail
cd /opt/masari
mode=${1:?usage: remote-deploy.sh deploy|rollback}
compose=(docker compose -f docker-compose.prod.yml)
mkdir -p backups

case "$mode" in
  deploy)
    : "${IMAGE_TAG:?}" "${GHCR_USER:?}"
    [[ $IMAGE_TAG =~ ^[0-9a-f]{40}$ ]] || { echo "Invalid IMAGE_TAG" >&2; exit 2; }
    read -r token
    printf '%s\n' "$token" | docker login ghcr.io -u "$GHCR_USER" --password-stdin
    trap 'docker logout ghcr.io >/dev/null 2>&1 || true' EXIT

    current=$(cat .deployed_tag 2>/dev/null || true)
    pg_id=$("${compose[@]}" ps -q postgres 2>/dev/null || true)
    if [ -n "$current" ] && [ -n "$pg_id" ]; then
      echo "Backing up the database..."
      "${compose[@]}" exec -T postgres sh -c 'pg_dumpall -U "$POSTGRES_USER"' | gzip > "backups/pre-${IMAGE_TAG}.sql.gz"
      find backups -name '*.sql.gz' -printf '%T@ %p\n' | sort -rn | tail -n +6 | cut -d' ' -f2- | xargs -r rm --
    fi

    export IMAGE_TAG
    "${compose[@]}" pull
    if "${compose[@]}" up -d --wait --wait-timeout 300 --remove-orphans; then
      if [ -n "$current" ] && [ "$current" != "$IMAGE_TAG" ]; then echo "$current" > .previous_tag; fi
      echo "$IMAGE_TAG" > .deployed_tag
      docker image prune -f
    else
      echo "Deployment failed." >&2
      if [ -n "$current" ]; then
        IMAGE_TAG=$current
        export IMAGE_TAG
        "${compose[@]}" up -d --wait --wait-timeout 300 || true
      fi
      exit 1
    fi
    ;;

  rollback)
    previous=$(cat .previous_tag 2>/dev/null || true)
    [ -n "$previous" ] || { echo "No previous tag recorded." >&2; exit 1; }
    IMAGE_TAG=$previous
    export IMAGE_TAG
    "${compose[@]}" up -d --wait --wait-timeout 300 --remove-orphans
    echo "$previous" > .deployed_tag
    echo "Rolled back to $previous. Database migrations are NOT undone; backups are in /opt/masari/backups."
    ;;

  *) echo "Unknown mode: $mode" >&2; exit 2 ;;
esac
```

### 4.10 `deploy/smoke-test.sh`

Adaptations: the protected route is `/api/profile` (there is no
`/api/profile/me`), and retries are longer because Java services have no
healthchecks and `docker compose up --wait` only waits for containers to be
running.

```bash
#!/usr/bin/env bash
# Runs from the GitHub runner after a deploy. Usage: smoke-test.sh <domain> [vm-host]
set -uo pipefail
domain=${1:?domain}
host=${2:-$domain}
api_path=${API_PATH:-/api/catalog/ecoles?size=1}
protected_path=${PROTECTED_PATH:-/api/profile}
fail=0
ok()  { echo "PASS  $1"; }
bad() { echo "FAIL  $1"; fail=1; }

check() { # check "<label>" <command...>
  local label=$1; shift
  if "$@" >/dev/null 2>&1; then ok "$label"; else bad "$label"; fi
}

check "front page over HTTPS" curl -fsS --retry 24 --retry-delay 5 --retry-all-errors --max-time 15 -o /dev/null "https://$domain/"
check "public API ($api_path)" curl -fsS --retry 36 --retry-delay 5 --retry-all-errors --max-time 15 -o /dev/null "https://$domain$api_path"

redirect=$(curl -sSI --max-time 10 "http://$domain/" || true)
if grep -qi '^location: https://' <<<"$redirect"; then ok "HTTP redirects to HTTPS"; else bad "HTTP redirects to HTTPS"; fi

headers=$(curl -sSI --max-time 10 "https://$domain/" || true)
for h in strict-transport-security x-content-type-options; do
  if grep -qi "^$h:" <<<"$headers"; then ok "header $h"; else bad "header $h"; fi
done

code=$(curl -s -o /dev/null -w '%{http_code}' --max-time 10 "https://$domain$protected_path" || true)
if [[ $code == 401 || $code == 403 ]]; then ok "protected route refuses anonymous access ($code)"; else bad "protected route returned $code instead of 401/403"; fi

for port in 5432 8761 8080 8081 8025; do
  if timeout 3 bash -c "exec 3<>/dev/tcp/$host/$port" 2>/dev/null; then bad "port $port is reachable from the internet"; else ok "port $port closed"; fi
done

exit $fail
```

## 5. Setup

### 5.1 Repository
1. Add the files above and delete `.github/workflows/catalog-service-ci.yml`.
2. Settings > Actions > General: default workflow permissions **read-only**;
   require actions to be pinned to a full commit SHA if available.
3. Turn on Dependabot alerts and secret scanning with push protection.
4. Protect `main` and require the **`ci-ok`** check. The repository is public,
   so branch protection is available without a paid plan.
5. Long-term test cleanup: move the `auth-service`, `recommendation-service`
   and `tracking-service` context tests to Testcontainers like catalog/profile.
   The CI Postgres + dev-key steps are the short-term unblock.

### 5.2 Azure VM (once)
1. Ubuntu 24.04, size `Standard_B2als_v2`, static public IP, auto-shutdown on.
   NSG: open 80 and 443 to everyone, 22 only to your IP.
2. Install Docker Engine with the Compose plugin from Docker's official
   repository. Do not install Caddy on the host. Add a 2 GB swap file.
3. Create a deploy user in the `docker` group, owner of `/opt/masari`. Create
   the production key pair on the VM (never the dev key):
   ```bash
   install -d -m 700 /opt/masari/secrets
   openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 \
     -out /opt/masari/secrets/jwt-private.pem
   openssl pkey -in /opt/masari/secrets/jwt-private.pem -pubout \
     -out /opt/masari/secrets/jwt-public.pem
   chmod 600 /opt/masari/secrets/jwt-private.pem
   chmod 644 /opt/masari/secrets/jwt-public.pem
   ```
   Create `/opt/masari/.env` from `deploy/.env.example` with `chmod 600`.
4. Point your domain's DNS A record at the VM's IP.
5. After the first start, create the databases (load `.env` into the shell
   first; `createdb` runs as the `postgres` superuser):
   ```bash
   set -a; . /opt/masari/.env; set +a
   for db in auth_db catalog_db profile_db recommendation_db tracking_db; do
     docker compose -f /opt/masari/docker-compose.prod.yml exec -T postgres \
       createdb -U "$DB_USER" "$db"
   done
   ```
6. Seed the catalog once after Hibernate has created the tables:
   ```bash
   set -a; . /opt/masari/.env; set +a
   docker compose -f /opt/masari/docker-compose.prod.yml exec -T postgres \
     psql -U "$DB_USER" -d catalog_db < infra/postgres/seed-catalog.sql
   ```
   (Run from a checkout, or copy `infra/postgres/seed-catalog.sql` to the VM.)

### 5.3 GitHub secrets and variables
| Type | Name | Value |
|---|---|---|
| Secret | `VM_USER` | Deploy user name |
| Secret | `VM_SSH_KEY` | Private key of a key pair used only for deploys |
| Secret | `VM_SSH_KNOWN_HOSTS` | Output of `ssh-keyscan -t ed25519 <host>`, checked against the VM fingerprint |
| Variable | `VM_HOST` | VM IP or DNS name |
| Variable | `DOMAIN` | Your domain |
| Secret | `AZURE_CLIENT_ID`, `AZURE_TENANT_ID`, `AZURE_SUBSCRIPTION_ID` | Only for starting and stopping the VM from the workflow |
| Variable | `AZURE_RESOURCE_GROUP`, `AZURE_VM_NAME` | Same |
| Variable (optional) | `DAST_COMPOSE_FILE`, `ZAP_TARGET`, `ZAP_OPENAPI_URL` | For the ZAP scan |

For Azure login, create an app registration with a federated credential for
`repo:<owner>/<repo>:ref:refs/heads/main`, and give it *Virtual Machine
Contributor* on the resource group only. If the student tenant blocks app
registrations, run deploy with `start_vm` and `stop_vm_after` unchecked and
start the VM yourself.

### 5.4 First deploy
1. Merge to `main` and wait for CI to finish. Copy the full commit SHA.
2. Actions > **Deploy (manual)** > Run workflow, paste the SHA.
3. Confirm the GHCR packages are linked to the repo (via the `image.source`
   label) and set to public visibility (repo is public; public packages are
   free).

## 6. Daily use
- **Deploy:** run the Deploy workflow with the SHA of a green `main` build.
- **Roll back:** run it again with an older SHA. A failed smoke check also rolls
  back automatically.
- **Save credit:** tick `stop_vm_after`, or deallocate the VM in the portal. A
  plain OS shutdown still bills compute.
- **Updates:** merge Dependabot's weekly pull requests.
- **Secret leak found by gitleaks:** treat the secret as compromised and rotate
  it. Deleting it from Git is not enough.
- **Image cleanup:** old SHA tags accumulate; add a retention workflow or delete
  old package versions periodically.

## 7. Authorization test template (Spring)

This is the most valuable security test in your app, and no scanner can write it
for you. Use the service-local path in MockMvc (`/profile`, not `/api/profile`,
because the gateway strips `/api`), and add one per protected resource.

```java
@SpringBootTest
@AutoConfigureMockMvc
class AuthorizationSecurityTest {

  @Autowired MockMvc mvc;

  @Test
  void anonymousIsRefused() throws Exception {
    mvc.perform(get("/profile")).andExpect(status().isUnauthorized());
  }

  @Test
  @WithMockUser(roles = "STUDENT")
  void studentCannotUseAdminRoutes() throws Exception {
    // Replace with a real admin-only route; no catalog admin route exists yet.
    mvc.perform(post("/admin/example").with(csrf())).andExpect(status().isForbidden());
  }

  @Test
  void tamperedOrExpiredTokenIsRefused() throws Exception {
    mvc.perform(get("/profile").header("Authorization", "Bearer " + tamperedToken()))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void studentCannotReadAnotherStudentsData() throws Exception {
    // Log in as student A, then request a resource that belongs to student B.
    // Expect 403 or 404, never 200.
  }

  private String tamperedToken() { /* valid token with one changed character, or alg=none */ return ""; }
}
```

Also add tests for the chatbot rate limit (if a limit exists) and for cookie
flags (`Secure`, `HttpOnly`, `SameSite`).

## 8. Known limits
- **First run will need fixes.** Names, ports and Spring variable names were
  adapted from the repo, but expect adjustments when the workflows first run.
- **OSV-Scanner blocks on CVSS 7 or higher even when no fix exists.** If a
  finding blocks you and nothing can be done, add a time-limited ignore in
  `osv-scanner.toml` with a reason. Verify the jq path against a real
  `osv.json`; if `max_severity` is absent, the count silently stays 0.
- **Semgrep and ZAP can be noisy at first.** Start with Semgrep on ERROR only
  and ZAP as report-only, then tighten later.
- **Pip-installed tools** (`zizmor`, `semgrep`) are pinned by version, not hash.
  The ZAP image is pinned by tag, not digest. Release binaries are pinned by
  SHA-256.
- **The DAST job** uses the development compose (no Caddy, so it does not test
  production TLS/headers) and needs the generated dev keys. Run active scans
  only against your own test stack, never production.
- **Memory:** seven JVMs plus PostgreSQL on a 4 GB VM is tight; keep the 2 GB
  swap and watch memory after first deploy.
- **Backups** are on the same VM (last 5 pre-deploy dumps). Rollback does not
  undo database migrations. Off-VM copy (Azure Blob) is not included yet.
- **Not included yet:** image signing (cosign), SonarCloud, end-to-end browser
  tests, centralized logs/metrics, automated GHCR image retention.
- **Repo-specific exclusions:** root `pfa-backend` and `config-service` are
  excluded from CI/Dependabot because they are not part of the deployed stack;
  wire them in deliberately if that changes.
