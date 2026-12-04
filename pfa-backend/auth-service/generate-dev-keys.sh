#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"
key_dir="src/main/resources/certs"
private_key="$key_dir/private.pem"
public_key="$key_dir/public.pem"

if [[ -e "$private_key" ]]; then
  echo "Refusing to overwrite existing development key: $private_key" >&2
  exit 1
fi

mkdir -p "$key_dir"
tmp_dir="$(mktemp -d)"
trap 'rm -rf "$tmp_dir"' EXIT

openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out "$tmp_dir/private.pem"
openssl pkey -in "$tmp_dir/private.pem" -pubout -out "$tmp_dir/public.pem"
install -m 600 "$tmp_dir/private.pem" "$private_key"
install -m 644 "$tmp_dir/public.pem" "$public_key"

echo "Generated local development keys in $key_dir"
