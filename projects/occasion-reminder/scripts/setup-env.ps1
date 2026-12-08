$ErrorActionPreference = 'Stop'
Set-Location (Split-Path $PSScriptRoot -Parent)
if (Test-Path -LiteralPath '.env') { throw '.env already exists. Keep your existing configuration.' }
function New-RandomSecret {
    $bytes = New-Object byte[] 32
    $generator = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    try { $generator.GetBytes($bytes) } finally { $generator.Dispose() }
    return [Convert]::ToBase64String($bytes)
}
$settings = @(
    ('DB_PASSWORD=' + (New-RandomSecret)),
    ('JWT_SECRET=' + (New-RandomSecret)),
    'APP_TIMEZONE=Asia/Kolkata',
    'CORS_ORIGIN=http://localhost:5173',
    'DEMO_ENABLED=true',
    ('DEMO_PASSWORD=' + (New-RandomSecret))
)
[IO.File]::WriteAllLines((Join-Path (Get-Location) '.env'), $settings)
Write-Host 'Created .env. Demo login: demo@occasio.local. Read DEMO_PASSWORD from .env.'
