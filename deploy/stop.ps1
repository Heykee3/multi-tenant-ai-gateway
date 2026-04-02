$ErrorActionPreference = "Stop"
$deployDir = Split-Path -Parent $MyInvocation.MyCommand.Path

Push-Location $deployDir
try {
    docker compose down
} finally {
    Pop-Location
}
