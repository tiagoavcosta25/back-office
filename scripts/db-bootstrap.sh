#!/usr/bin/env bash
set -euo pipefail

DB_NAME="back_office"
DB_USER="back_office"

if ! command -v docker >/dev/null 2>&1; then
  echo "Error: docker is not installed or is not available on PATH." >&2
  exit 1
fi

if ! docker compose version >/dev/null 2>&1; then
  echo "Error: Docker Compose is not available via 'docker compose'." >&2
  exit 1
fi

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"
cd "${REPO_ROOT}"

docker compose up -d postgres pgadmin

for attempt in {1..60}; do
  if docker compose exec -T postgres pg_isready -U "${DB_USER}" -d "${DB_NAME}" >/dev/null 2>&1; then
    exit 0
  fi

  sleep 1
done

echo "Error: postgres did not become ready within 60 seconds." >&2
exit 1
