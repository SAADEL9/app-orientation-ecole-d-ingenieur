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
