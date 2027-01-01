# Azure deployment with Terraform — runbook

Status: **ready**. Terraform infrastructure is in `infra/terraform/`; the
deploy files and workflow are in `deploy/` and `.github/workflows/deploy.yml`
(see step 1). Companion to `AZURE_CICD_PLAN.md`, which describes the CI/CD and
security pipeline.

Target: one Ubuntu 24.04 VM on Azure running the Docker Compose stack behind
Caddy (HTTPS), with images pulled from GHCR. Terraform creates the infrastructure;
GitHub Actions deploys the app.

## Overview

```
Terraform (once, from your laptop)          GitHub Actions / VM
──────────────────────────────────          ─────────────────────────────
Resource group                              CI on main → images pushed to GHCR
VNet + subnet + NSG                         Deploy (manual) workflow:
Public IP + NIC                               copy deploy/ files
Ubuntu VM + cloud-init:                       → pull image tag → backup DB
  swap, Docker, /opt/masari,                  → docker compose up --wait
  production RSA key pair                     → smoke tests → rollback on failure
Auto-shutdown schedule
Deploy identity: managed identity + GitHub OIDC
```

## 0. Prerequisites

- An Azure subscription (Azure for Students works). `az login` must work.
- Terraform >= 1.6 and Azure CLI installed locally.
- SSH client and `git`.
- The repo pushed to GitHub (`SAADEL9/app-orientation-ecole-d-ingenieur`).
- Optional: a domain name. Without one, use `<public-ip>.sslip.io` — Caddy gets
  a Let's Encrypt certificate for it just like a normal domain.

Check available VM size in your region before choosing one:

```bash
# Azure for Students policies restrict regions; switzerlandnorth is allowed
# there and supports the auto-shutdown schedule.
az vm list-skus -l switzerlandnorth --size Standard_B2as_v2 -o table
# fallback if unavailable: Standard_B2s_v2 (also 8 GB)
```

## 1. Repository files

Terraform lives in `infra/terraform/` (already added):

```
infra/terraform/
├── versions.tf             # terraform >= 1.6, azurerm ~> 4.0
├── variables.tf            # location, vm_size, SSH key/CIDR, shutdown, tags
├── main.tf                 # RG, VNet/subnet, NSG, public IP, NIC, VM, auto-shutdown, deploy identity
├── cloud-init.yaml.tftpl   # swap, Docker Engine + compose plugin, /opt/masari, RSA keys
├── outputs.tf              # public_ip, ssh_command, dns_target, RG/VM names, deploy_client_id
├── terraform.tfvars.example
└── .gitignore              # .terraform/, *.tfstate*, terraform.tfvars
```

`main.tf` creates:

| Resource | Details |
|---|---|
| Resource group | `rg-masari-prod` in `var.location` |
| VNet + subnet | `10.10.0.0/16`, `10.10.1.0/24` |
| NSG | Inbound 80/443 from internet; 22 only from `ssh_allowed_cidr` |
| Public IP | Standard SKU, static |
| NIC + VM | Ubuntu 24.04 (`Canonical:ubuntu-24_04-lts:server:latest`), SSH key only, no password |
| Auto-shutdown | `azurerm_dev_test_global_vm_shutdown_schedule` at `auto_shutdown_time` in `auto_shutdown_tz` |
| Deploy identity | User-assigned managed identity `id-masari-prod-deploy`, GitHub OIDC federated credential for `main`, and narrowly scoped **Network Contributor** (NSG) plus **Virtual Machine Contributor** (VM) roles |

`cloud-init` runs on first boot and:

- creates a 2 GB swap file and adds it to `/etc/fstab`;
- installs Docker Engine, Buildx and the Compose plugin from Docker's official
  apt repo;
- adds the admin user to the `docker` group;
- creates `/opt/masari`, `/opt/masari/backups`, `/opt/masari/secrets` owned by
  the admin user;
- generates the **production** JWT RSA key pair on the VM (private key never
  leaves the VM):
  - `/opt/masari/secrets/jwt-private.pem` — owned by `1001:1001`, mode `600`
    (`auth-service` runs as uid 1001 in its container);
  - `/opt/masari/secrets/jwt-public.pem` — mode `644`.

Terraform does not store app secrets: `/opt/masari/.env` is written once on the
VM (step 5). State stays local in `infra/terraform/terraform.tfstate` (gitignored);
add an Azure Storage backend later if more than one person needs to run Terraform.

App deployment files (added):

```
deploy/
├── docker-compose.prod.yml
├── Caddyfile
├── .env.example
├── remote-deploy.sh
└── smoke-test.sh
.github/workflows/deploy.yml
```

`remote-deploy.sh` handles both:

- **Create databases idempotently before the full stack starts**, otherwise the
  first deploy fails because Hibernate cannot connect to a missing database.
  Bring up `postgres` first, wait for healthy, run `createdb` for each missing
  database (`auth_db`, `catalog_db`, `profile_db`, `recommendation_db`,
  `tracking_db`), then `up -d --wait` as planned.
- Mount the production keys as in the plan (`jwt-private.pem` / `jwt-public.pem`
  → `/run/secrets/`) and point both `RSA_PRIVATE_KEY` and `RSA_PUBLIC_KEY` at
  those files with the `file:` prefix.

No CI change is needed: `.github/workflows/ci.yml` already builds and pushes
`ghcr.io/<owner>/<repo>-<service>:<full-sha>` on every push to `main`.

## 2. Prepare the deploy SSH key

```bash
ssh-keygen -t ed25519 -C masari-deploy -f ~/.ssh/masari_deploy
```

- Public key (`~/.ssh/masari_deploy.pub`) goes into `terraform.tfvars`.
- Private key goes into the GitHub secret `VM_SSH_KEY` (step 6).

## 3. Configure and apply Terraform

```bash
cd infra/terraform
cp terraform.tfvars.example terraform.tfvars
```

Edit `terraform.tfvars`:

```hcl
location            = "switzerlandnorth"
project_name        = "masari"
vm_size             = "Standard_B2as_v2"
admin_username      = "masari"
ssh_public_key_path = "~/.ssh/masari_deploy.pub"
ssh_allowed_cidr    = "<your-public-ip>/32"    # curl -s ifconfig.me
auto_shutdown_time  = "2300"
auto_shutdown_tz    = "Morocco Standard Time"
```

Apply:

```bash
az login
terraform init
terraform plan -out=tfplan
terraform apply tfplan
```

Outputs:

```
public_ip   = "20.x.x.x"
ssh_command = "ssh masari@20.x.x.x"
dns_target  = "20.x.x.x"
vm_name         = "vm-masari-prod"
rg_name         = "rg-masari-prod"
deploy_client_id = "<uuid>"
```

Do not commit `terraform.tfstate*` or `terraform.tfvars`.

## 4. Point DNS at the VM

- **With a domain:** create an `A` record (e.g. `masari.example.com`) pointing to
  `public_ip`.
- **Without a domain:** use `<public_ip>.sslip.io` as the domain.

Verify before deploying (Caddy needs the name to resolve to the VM for the TLS
certificate):

```bash
dig +short masari.example.com
```

## 5. Prepare the VM

Wait for cloud-init, then verify the setup:

```bash
ssh masari@<public_ip> 'cloud-init status --wait'
ssh masari@<public_ip> 'docker version --format "{{.Server.Version}}"; docker compose version; free -h; ls -l /opt/masari/secrets'
```

Create `/opt/masari/.env` on the VM from `deploy/.env.example`:

```bash
ssh masari@<public_ip>
cat > /opt/masari/.env <<'EOF'
DOMAIN=masari.example.com
IMAGE_PREFIX=ghcr.io/saadel9/app-orientation-ecole-d-ingenieur
DB_USER=masari
DB_PASSWORD=<strong-password>
FRONTEND_URL=https://masari.example.com
GOOGLE_CLIENT_ID=<google-oauth-client-id>
SMTP_HOST=
SMTP_PORT=587
SMTP_USER=
SMTP_PASSWORD=
MAIL_FROM=no-reply@masari.example.com
GRAFANA_ADMIN_USER=admin
GRAFANA_ADMIN_PASSWORD=<output-of-openssl-rand-base64-32>
GRAFANA_BIND_PORT=3000
EOF
chmod 600 /opt/masari/.env
```

Generate the Grafana password with `openssl rand -base64 32` and paste its
output into `.env`. The production workflow refuses the example placeholder or
a password shorter than 24 characters.

- `APP_COOKIE_SECURE=true` is already set in `docker-compose.prod.yml`, so the
  site must be served over HTTPS (Caddy does this).
- Leave `SMTP_*` empty if you do not need password-reset emails for now.
- Add `https://<DOMAIN>` to the authorized JavaScript origins of your Google
  OAuth client.

### Open the monitoring dashboard

Prometheus scrapes the Java Actuator endpoints and the coach IA `/metrics`
endpoint on the private Compose network. Grafana and Prometheus are not exposed
to the internet; Grafana binds only to the VM loopback interface. Open an SSH
tunnel from your computer:

```bash
ssh -N -L 3000:127.0.0.1:3000 masari@<public_ip>
```

Then open `http://localhost:3000` and sign in with the credentials in the VM's
`/opt/masari/.env`. The **Masari application overview** dashboard and Prometheus
data source are provisioned automatically. Prometheus retains 15 days of data.

## 6. Configure GitHub

Settings → Secrets and variables → Actions:

| Type | Name | Value |
|---|---|---|
| Secret | `VM_USER` | `masari` (same as `admin_username`) |
| Secret | `VM_SSH_KEY` | contents of `~/.ssh/masari_deploy` (private key) |
| Secret | `VM_SSH_KNOWN_HOSTS` | output of `ssh-keyscan -t ed25519 <public_ip>` |
| Variable | `VM_HOST` | `<public_ip>` |
| Variable | `DOMAIN` | `masari.example.com` or `<public_ip>.sslip.io` |

Verify the scanned host key before trusting it (first manual `ssh` connection
and compare the fingerprint).

### Azure managed identity for the Deploy workflow

The production workflow uses OIDC to start the VM when needed and temporarily
allow the runner's IP on port 22 in the NSG, then removes that rule. Automatic
deploys run only after CI succeeds for a push to `main`; the manual workflow
supports redeploying a previously validated SHA.

Terraform creates a user-assigned managed identity (`id-masari-prod-deploy`) with
a GitHub OIDC federated credential for pushes to the repository's `main` branch.
It grants **Network Contributor** only on the VM's NSG and **Virtual Machine
Contributor** only on the VM. This needs no Entra ID app-registration
permissions (which student tenants often block).

1. From `infra/terraform`, run `terraform apply`.
2. Read `terraform output -raw deploy_client_id`.
3. Add secrets `AZURE_CLIENT_ID` (the `deploy_client_id` output),
   `AZURE_TENANT_ID` (`az account show --query tenantId -o tsv`),
   `AZURE_SUBSCRIPTION_ID` (`az account show --query id -o tsv`), and variable
   `AZURE_RESOURCE_GROUP` (`rg-masari-prod`). Set `AZURE_VM_NAME` to the
   Terraform `vm_name` output so the workflow starts the intended VM.
4. Store the Actions variables at repository scope. The deploy job does not use
   a GitHub environment, so environment-scoped variables and approval rules do
   not apply.

If login fails with `AADSTS700213`, check the `subject claim` in the workflow log
and update `azurerm_federated_identity_credential.github_main.subject` to match.

## 7. First deploy

1. Push/merge to `main` and wait for **CI** to finish green. The deploy workflow
   starts automatically using that exact commit SHA.
2. To redeploy an older revision, Actions → **Deploy** → Run workflow with
   `image_tag` set to a full SHA that has a successful CI run on `main`.
3. The workflow opens port 22 in the NSG for the runner's IP (and removes the
   rule even on failure), copies `deploy/` files to `/opt/masari`, logs in to
   GHCR, pulls the images, creates missing databases, backs them up, starts the
   stack, then runs the smoke checks. A failed smoke test rolls back.

If GHCR pulls fail, make sure the seven Spring service images, the `coach-ia`
image and the `frontend` image
exist under the commit SHA and that the **Deploy** workflow has `packages: read`
access to them (package settings → visibility public also works for a public
repo).

## 8. Seed the catalog (once)

The catalog tables are created by Hibernate on first start, so seed after the
first successful deploy:

```bash
scp infra/postgres/seed-catalog.sql masari@<public_ip>:/opt/masari/
ssh masari@<public_ip>
cd /opt/masari
set -a; . ./.env; set +a
docker compose -f docker-compose.prod.yml exec -T postgres \
  psql -U "$DB_USER" -d catalog_db < seed-catalog.sql
```

## 9. Verify

```bash
# From your laptop
bash deploy/smoke-test.sh <DOMAIN> <public_ip>
```

Or manually:

- `https://<DOMAIN>/` loads the Angular app.
- `https://<DOMAIN>/api/catalog/ecoles?size=1` returns the catalog.
- `https://<DOMAIN>/api/profile` returns 401/403 without a token.
- Ports 5432, 8761, 8080, 8081, 8025 are closed from the internet (NSG + only
  Caddy publishes ports).
- On the VM: `docker compose -f /opt/masari/docker-compose.prod.yml ps` — all
  services healthy/running.

## 10. Day-2 operations

| Task | How |
|---|---|
| Deploy a new version | Merge to `main`; successful CI deploys automatically |
| Roll back | Run **Deploy** manually with an older SHA whose `ci-ok` gate passed; failed smoke checks also roll back automatically |
| Check deployed tag | `cat /opt/masari/.deployed_tag` on the VM |
| Pre-deploy backups | `/opt/masari/backups/pre-<sha>-<timestamp>.sql.gz` on the VM (last 5 kept) |
| Save credit | Run `az vm deallocate -g rg-masari-prod -n vm-masari-prod`, or rely on auto-shutdown; a plain OS shutdown still bills compute |
| Change infrastructure | Edit `terraform.tfvars`, run `terraform apply` |
| Rotate the JWT keys | Regenerate in `/opt/masari/secrets` (uid 1001, mode 600 for the private key) and redeploy |
| Delete everything | `terraform destroy` — **deletes the VM, its disk and the database volumes** (take a backup first) |

## Cost and sizing notes

- `Standard_B2as_v2` has 8 GB RAM, enough headroom for seven JVMs + PostgreSQL;
  Prometheus and Grafana add up to 640 MB of container limits. The 2 GB swap
  and per-container `mem_limit` values are the safety net.
  Watch `free -h` and `docker stats` after the first deploy.
- Auto-shutdown plus deallocation after demos keeps the student credit from
  draining. Start the VM (`az vm start`) before running the Deploy workflow.
- Local Terraform state is fine for a single operator; do not commit it.

## Troubleshooting

- **Caddy certificate fails:** check DNS points to the IP and NSG allows 80/443
  from the internet; `docker logs` of the `caddy` container on the VM.
- **`auth-service` restarts on boot:** check the key files are readable by uid
  1001 (`ls -l /opt/masari/secrets`) and that `/opt/masari/.env` exists.
- **Java service fails with "database does not exist":** run the database
  creation commands from the plan manually, or redeploy once the updated
  `remote-deploy.sh` is in place.
- **HTTP 502 on `/api/...`:** give Eureka and the gateway a minute after startup,
  then check `docker compose -f /opt/masari/docker-compose.prod.yml logs api-gateway`
  on the VM (only Caddy is reachable from outside).
- **Grafana is unreachable:** verify the SSH tunnel is running and Grafana is
  healthy with `docker compose -f /opt/masari/docker-compose.prod.yml ps grafana`.
- **Prometheus targets are down:** check that each service exposes its metrics
  endpoint and inspect `docker compose -f /opt/masari/docker-compose.prod.yml logs prometheus`.
- **`terraform apply` fails on VM size:** pick another size/region that has
  capacity (see step 0).
