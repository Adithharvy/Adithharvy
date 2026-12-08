$ErrorActionPreference = 'Stop'
Set-Location (Split-Path $PSScriptRoot -Parent)
Write-Host 'Running Java unit tests (integration tests run only if ENABLE_DB_TESTS=true).'
Push-Location backend
try {
    & mvn -B verify
    if ($LASTEXITCODE -ne 0) { throw 'Backend verification failed.' }
} finally { Pop-Location }
Push-Location frontend
try {
    & npm ci --no-audit --no-fund
    if ($LASTEXITCODE -ne 0) { throw 'Frontend dependency installation failed.' }
    & npm test
    if ($LASTEXITCODE -ne 0) { throw 'Frontend tests failed.' }
    & npm run build
    if ($LASTEXITCODE -ne 0) { throw 'Frontend build failed.' }
} finally { Pop-Location }
Write-Host 'Verification passed. Check Maven output to confirm whether integration tests were enabled.'
