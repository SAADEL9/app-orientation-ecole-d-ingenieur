#!/usr/bin/env bash
# Runs on the VM from /opt/masari. Reads the GHCR token from stdin.
# Usage: printf '%s\n' "$TOKEN" | GHCR_USER=<actor> IMAGE_TAG=<40-char-sha> bash remote-deploy.sh deploy
set -Eeuo pipefail
cd "$(dirname "$0")"
mode=${1:-deploy}
compose=(docker compose -f docker-compose.prod.yml)

[[ $mode == deploy ]] || { echo "usage: remote-deploy.sh deploy" >&2; exit 2; }
: "${IMAGE_TAG:?}" "${GHCR_USER:?}"
[[ $IMAGE_TAG =~ ^[0-9a-f]{40}$ ]] || { echo "IMAGE_TAG must be a full 40-character commit SHA" >&2; exit 2; }
[ -f .env ] || { echo "/opt/masari/.env is missing (copy deploy/.env.example and fill it)" >&2; exit 2; }

set -a
. ./.env
set +a
: "${DOMAIN:?}" "${DB_USER:?}" "${DB_PASSWORD:?}" "${GRAFANA_ADMIN_PASSWORD:?}"
[[ "$GRAFANA_ADMIN_PASSWORD" != "replace-with-generated-random-password" ]] || {
  echo "Set GRAFANA_ADMIN_PASSWORD in /opt/masari/.env before deploying" >&2
  exit 2
}
[[ ${#GRAFANA_ADMIN_PASSWORD} -ge 24 ]] || {
  echo "GRAFANA_ADMIN_PASSWORD must be at least 24 characters" >&2
  exit 2
}

mkdir -p backups

read -r token || true
[ -n "${token:-}" ] || { echo "GHCR token missing on stdin" >&2; exit 2; }
printf '%s\n' "$token" | docker login ghcr.io -u "$GHCR_USER" --password-stdin >/dev/null
trap 'docker logout ghcr.io >/dev/null 2>&1 || true' EXIT

# Start PostgreSQL alone so databases can be created and backed up first.
"${compose[@]}" up -d --wait --wait-timeout 120 postgres

for db in auth_db catalog_db profile_db recommendation_db tracking_db; do
  exists=$("${compose[@]}" exec -T postgres psql -U "$DB_USER" -d postgres -tAc "SELECT 1 FROM pg_database WHERE datname='$db'")
  if [ "$exists" != "1" ]; then
    echo "Creating database $db"
    "${compose[@]}" exec -T postgres createdb -U "$DB_USER" "$db"
  fi
done

stamp=$(date -u +%Y%m%dT%H%M%SZ)
"${compose[@]}" exec -T postgres pg_dumpall -U "$DB_USER" | gzip > "backups/pre-${IMAGE_TAG}-${stamp}.sql.gz"
find backups -name '*.sql.gz' -printf '%T@ %p\n' | sort -rn | tail -n +6 | cut -d' ' -f2- | xargs -r rm --

previous=$(cat .deployed_tag 2>/dev/null || true)

rollback() {
  if [ -z "$previous" ]; then
    echo "No previous tag recorded; cannot roll back" >&2
    exit 1
  fi
  echo "Rolling back to $previous" >&2
  IMAGE_TAG=$previous
  export IMAGE_TAG
  "${compose[@]}" up -d --wait --wait-timeout 300 --remove-orphans || true
  # Caddyfile is bind-mounted: compose does not recreate Caddy when its content changes.
  "${compose[@]}" restart caddy >/dev/null 2>&1 || true
  echo "$previous" > .deployed_tag
  exit 1
}

export IMAGE_TAG
"${compose[@]}" pull
if ! "${compose[@]}" up -d --wait --wait-timeout 300 --remove-orphans; then
  echo "Stack failed to start with $IMAGE_TAG" >&2
  rollback
fi

# Caddyfile is bind-mounted: compose does not recreate Caddy when its content changes.
if ! "${compose[@]}" restart caddy; then
  echo "Caddy failed to restart with $IMAGE_TAG" >&2
  rollback
fi

if ! bash smoke-test.sh "$DOMAIN" "${SMOKE_HOST:-$DOMAIN}"; then
  echo "Smoke tests failed for $IMAGE_TAG" >&2
  rollback
fi

echo "$IMAGE_TAG" > .deployed_tag
docker image prune -f >/dev/null
echo "Deployed $IMAGE_TAG"
