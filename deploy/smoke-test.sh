#!/usr/bin/env bash
# Smoke and security checks. Usage: smoke-test.sh <domain> [host]
set -uo pipefail
domain=${1:?usage: smoke-test.sh <domain> [host]}
host=${2:-$domain}
api_path=${API_PATH:-/api/catalog/ecoles?size=1}
protected_path=${PROTECTED_PATH:-/api/profile}
fail=0
ok()  { echo "PASS  $1"; }
bad() { echo "FAIL  $1"; fail=1; }

check() {
  local label=$1
  shift
  if "$@" >/dev/null 2>&1; then ok "$label"; else bad "$label"; fi
}

check "front page over HTTPS" curl -fsS --retry 24 --retry-delay 5 --retry-all-errors --max-time 15 -o /dev/null "https://$domain/"
check "public API ($api_path)" curl -fsS --retry 36 --retry-delay 5 --retry-all-errors --max-time 15 -o /dev/null "https://$domain$api_path"
check "coach health" curl -fsS --retry 24 --retry-delay 5 --retry-all-errors --max-time 15 -o /dev/null "https://$domain/api/coach/health"

redirect=$(curl -sSI --max-time 10 "http://$domain/" || true)
if grep -qi '^location: https://' <<<"$redirect"; then ok "HTTP redirects to HTTPS"; else bad "HTTP redirects to HTTPS"; fi

headers=$(curl -sSI --max-time 10 "https://$domain/" || true)
for h in strict-transport-security x-content-type-options; do
  if grep -qi "^$h:" <<<"$headers"; then ok "header $h"; else bad "header $h"; fi
done

code=$(curl -s -o /dev/null -w '%{http_code}' --max-time 10 "https://$domain$protected_path" || true)
if [[ $code == 401 || $code == 403 ]]; then ok "protected route refuses anonymous access ($code)"; else bad "protected route returned $code instead of 401/403"; fi

for port in 5432 8761 8080 8081 8025; do
  if timeout 3 bash -c "exec 3<>/dev/tcp/$host/$port" 2>/dev/null; then
    bad "port $port is reachable from the internet"
  else
    ok "port $port closed"
  fi
done

exit $fail
