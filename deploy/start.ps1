$ErrorActionPreference = "Stop"
$deployDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$envFile = Join-Path $deployDir ".env"
$exampleEnvFile = Join-Path $deployDir ".env.example"

if (-not (Test-Path $envFile)) {
    Copy-Item $exampleEnvFile $envFile
    Write-Host "Created deploy/.env from deploy/.env.example"
}

Push-Location $deployDir
try {
    docker compose up -d --build
    Write-Host "Services are starting. Frontend: http://localhost:$((Get-Content $envFile | Where-Object { $_ -match '^FRONTEND_PORT=' } | ForEach-Object { ($_ -split '=', 2)[1] }) )"
} finally {
    Pop-Location
}
