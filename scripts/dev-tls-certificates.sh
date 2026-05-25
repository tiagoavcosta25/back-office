#!/usr/bin/env sh
set -eu

if ! command -v mkcert >/dev/null 2>&1; then
  echo "mkcert is required. Install it first, for example: brew install mkcert"
  exit 1
fi

mkdir -p certs

mkcert -install
mkcert \
  -cert-file certs/fullchain.pem \
  -key-file certs/privkey.pem \
  localhost 127.0.0.1 ::1

echo "Created local TLS certificates:"
echo "  certs/fullchain.pem"
echo "  certs/privkey.pem"
