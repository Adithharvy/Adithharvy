#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")/.."
echo 'Running Java unit tests (integration tests run only if ENABLE_DB_TESTS=true).'
(cd backend && mvn -B verify)
(cd frontend && npm ci --no-audit --no-fund && npm test && npm run build)
echo 'Verification passed. Check Maven output to confirm whether integration tests were enabled.'
