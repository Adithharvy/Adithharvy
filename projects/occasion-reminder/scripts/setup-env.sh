#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")/.."
if [ -e .env ]; then echo '.env already exists. Keep your existing configuration.' >&2; exit 1; fi
umask 077
{
  printf 'DB_PASSWORD=%s\n' "$(openssl rand -hex 32)"
  printf 'JWT_SECRET=%s\n' "$(openssl rand -hex 32)"
  printf 'APP_TIMEZONE=Asia/Kolkata\nCORS_ORIGIN=http://localhost:5173\nDEMO_ENABLED=true\n'
  printf 'DEMO_PASSWORD=%s\n' "$(openssl rand -hex 16)"
} > .env
echo 'Created .env. Demo login: demo@occasio.local. Read DEMO_PASSWORD from .env.'
