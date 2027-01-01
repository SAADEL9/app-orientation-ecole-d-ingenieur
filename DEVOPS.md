# Masari DevOps guide

This document explains the CI/CD, security checks, Azure deployment, and
production monitoring for Masari. The application overview is in the root
[README](README.md); Terraform and first-time Azure setup are covered in the
[Azure deployment runbook](AZURE_TERRAFORM_DEPLOY.md).

## CI/CD at a glance

| Workflow | When it runs | What it does |
|---|---|---|
| `CI` | Every pull request; pushes to `main`, `develop`, `feature/**`, `fix/**` and `chore/**` | Detects project modules, runs tests and security gates, builds and scans container images |
| `Deploy` | Called by CI after `ci-ok` passes on a push to `main`; also available manually on `main` | Starts the Azure VM if needed, deploys the matching SHA, runs smoke checks and rolls back on failure |
| `DAST (OWASP ZAP)` | Relevant pull requests and `main` pushes, weekly on Monday at 03:00 UTC, or manually | Starts a temporary local Compose stack, scans it with ZAP baseline and uploads reports |

The CI workflow builds images for each deployed Dockerfile: the seven Spring
services, Coach IA, and the frontend. Images are tagged with the full commit
SHA. They are pushed to GHCR only from `main`, with an SBOM and build
provenance. Trivy blocks images that contain fixed critical vulnerabilities.

## CI checks

The `ci-ok` job is the single required status check recommended for branch
protection. It waits for the other CI jobs and fails if a required job fails or
is cancelled.

- **Secret detection:** Gitleaks scans the repository history.
- **Workflow review:** zizmor checks GitHub Actions workflows. Deploy is a
  reusable workflow called by CI after `ci-ok`, rather than using `workflow_run`.
- **Static analysis:** Semgrep runs its default and OWASP Top 10 rules and
  blocks on error-severity findings.
- **Dependencies:** OSV-Scanner scans dependency files and blocks on CVSS 7+
  findings. Scanner execution/configuration errors fail the job too.
- **Dockerfiles and production Compose:** Hadolint checks Dockerfiles. Compose
  validation ensures production services do not publish ports except Caddy and
  Grafana's loopback-only port, and that the production stack has no build steps.
- **Tests:** Maven `verify` runs for detected Java services, Angular unit tests
  and build run for the frontend, and pytest runs for Coach IA.
- **Images:** each image is built, scanned by Trivy, and pushed to GHCR from
  `main` only.
- **DAST:** ZAP baseline output is uploaded as an artifact. The current scan is
  report-first (`-I`); use its findings to tune rules before making it a release
  gate.

Actions are pinned to commit SHAs. Dependabot checks GitHub Actions, production
Docker images and Coach IA Python dependencies weekly. The Trivy binary version
and its SHA-256 are pinned in the CI workflow and need a deliberate update.

## Automatic and manual deployment

### Automatic deployment

1. A push to `main` runs CI and builds, scans and pushes the images for that
   commit SHA to GHCR.
2. After all checks and the `ci-ok` gate pass, CI calls the reusable Deploy
   workflow with the same SHA.
3. Deploy logs in to Azure using OIDC, starts the VM if it is stopped, and
   temporarily allows the GitHub runner's IP on SSH port 22 in the VM's NSG.
4. It copies the deployment Compose, Caddy, scripts and monitoring files to
   `/opt/masari`, then runs the remote deployment script.
5. The VM backs up PostgreSQL, pulls the SHA-tagged images, starts the stack,
   and runs the smoke checks. A failed startup or smoke check triggers rollback
   to the previously deployed SHA. The temporary NSG rule is removed at the end.

### Manual redeploy or rollback

Open **Actions → Deploy → Run workflow** from the `main` branch and provide a
full 40-character commit SHA. The workflow checks that the `ci-ok` job passed on
`main` for that SHA before deploying. This works for rollback even if a prior
deployment failed after CI succeeded.

### Required GitHub configuration

Create a GitHub Actions environment named `production`. Optional required
reviewers can add a human approval before deployment. Configure these repository
or environment secrets:

| Secret | Value |
|---|---|
| `AZURE_CLIENT_ID` | Terraform `deploy_client_id` output |
| `AZURE_TENANT_ID` | Azure tenant ID |
| `AZURE_SUBSCRIPTION_ID` | Azure subscription ID |
| `VM_USER` | Linux deployment user, normally `masari` |
| `VM_SSH_KEY` | Private SSH deploy key |
| `VM_SSH_KNOWN_HOSTS` | Verified SSH host key line for the VM |

Configure these Actions variables:

| Variable | Value |
|---|---|
| `AZURE_RESOURCE_GROUP` | Terraform resource group output |
| `AZURE_VM_NAME` | Terraform VM name output |
| `VM_HOST` | VM public IP or DNS name |

`GITHUB_TOKEN` is supplied by GitHub Actions. The deploy workflow requests only
the permissions it needs: read access to the package and workflow run data, and
OIDC token issuance. Terraform binds the identity to the `production`
environment and scopes Azure roles to the VM and NSG. Apply Terraform after
changing this federation or its role assignments. Follow
[AZURE_TERRAFORM_DEPLOY.md](AZURE_TERRAFORM_DEPLOY.md) for key setup, Terraform
and the first deploy.

The VM also needs a private `/opt/masari/.env` file. Set a unique Grafana admin
password there before deploying:

```bash
openssl rand -base64 32
```

Put the output in `GRAFANA_ADMIN_PASSWORD` and set the file mode to `600`. The
deployment script rejects the checked-in placeholder and passwords shorter
than 24 characters. Keep this file and database credentials off GitHub and out
of the repository.

## Prometheus and Grafana

The production Compose stack configures Prometheus to scrape the seven Spring
services at `/actuator/prometheus`, Coach IA at `/metrics`, and Prometheus
itself. Spring services export Micrometer HTTP/JVM metrics; Coach IA exports
FastAPI request counters, sizes and durations. The provisioned **Masari
application overview** Grafana dashboard displays scrape availability, Spring
request rate and p95 latency, JVM heap and CPU, and Coach IA request rate.

Prometheus keeps 15 days of metrics in a named volume. Grafana dashboards and
its database are stored in a separate named volume. Neither Prometheus nor the
application metrics endpoints publish a public port. Grafana binds to
`127.0.0.1:3000` on the VM; no Azure NSG rule is needed for it.

From your computer, open an SSH tunnel:

```bash
ssh -N -L 3000:127.0.0.1:3000 masari@<vm-public-ip>
```

Then open <http://localhost:3000> and sign in with the admin credentials in the
VM's `.env` file. Provisioned dashboards and the Prometheus data source appear
automatically after deployment.

The current setup monitors application metrics. It does not yet scrape VM host
or PostgreSQL exporter metrics and it does not send alert notifications.

## OWASP ZAP

The DAST workflow generates disposable development RSA keys, builds the local
Compose stack, waits for the frontend, then runs the ZAP baseline scan against
`http://localhost`. It uses no Azure credentials and does not scan the live
production VM. Reports are uploaded for 30 days, including when the scan fails.
The baseline scan is passive and report-first; review reports before tightening
severity thresholds.

## Troubleshooting

- **Trivy job fails:** inspect the reported critical CVEs and determine whether
  to update the affected base image or dependency. The gate ignores
  vulnerabilities without a fix; scanner/download failures also fail closed.
- **Manual deploy rejects a SHA:** confirm that the SHA belongs to `main` and
  that its CI run contains a successful `ci-ok` job.
- **Azure OIDC login fails:** check the `production` environment exists, the
  Terraform federated subject matches it, and the client, tenant and
  subscription IDs are correct.
- **Deployment reports a missing Grafana password:** update
  `/opt/masari/.env` with a generated password of at least 24 characters.
- **Grafana shows down Prometheus targets:** inspect
  `docker compose -f /opt/masari/docker-compose.prod.yml logs prometheus` on
  the VM and verify the service's `/actuator/prometheus` or `/metrics` endpoint.
- **Grafana cannot be opened:** check that the SSH tunnel is still running and
  Grafana is listening on the VM's loopback port 3000.
