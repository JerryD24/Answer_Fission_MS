# Used by run-all-services.ps1 - finds npm after PATH refresh or standard Node install path.
$ErrorActionPreference = "Continue"

$env:Path = [System.Environment]::GetEnvironmentVariable("Path", "Machine") + ";" +
            [System.Environment]::GetEnvironmentVariable("Path", "User")

$RepoRoot = Resolve-Path (Join-Path $PSScriptRoot "..")
Set-Location (Join-Path $RepoRoot "frontend")

Write-Host "=== Frontend (3000) ===" -ForegroundColor Cyan

function Invoke-Npm {
    param([string[]]$Arguments)
    $npmCmd = Get-Command npm -ErrorAction SilentlyContinue
    if ($npmCmd) {
        & npm @Arguments
        return $LASTEXITCODE
    }
    $bundled = Join-Path ${env:ProgramFiles} "nodejs\npm.cmd"
    if (Test-Path $bundled) {
        & $bundled @Arguments
        return $LASTEXITCODE
    }
    $pf86 = [Environment]::GetEnvironmentVariable("ProgramFiles(x86)")
    $bundled86 = if ($pf86) { Join-Path $pf86 "nodejs\npm.cmd" } else { "" }
    if ($bundled86 -and (Test-Path $bundled86)) {
        & $bundled86 @Arguments
        return $LASTEXITCODE
    }
    return -1
}

if ((Invoke-Npm @("-v")) -ne 0) {
    Write-Host ""
    Write-Host "npm was not found." -ForegroundColor Red
    Write-Host "  1. Install Node.js LTS: https://nodejs.org/en/download/prebuilt-installer (Windows Installer)." -ForegroundColor Yellow
    Write-Host "  2. Close ALL terminals and Cursor/IDE, then open a NEW PowerShell." -ForegroundColor Yellow
    Write-Host "  3. Run Run-All-Services.bat again - or run backend only:" -ForegroundColor Yellow
    Write-Host "     powershell -File `"$RepoRoot\scripts\run-all-services.ps1`" -SkipFrontend" -ForegroundColor Gray
    Write-Host ""
    Write-Host "API still works without the UI: use Gateway http://localhost:8080 or Postman." -ForegroundColor Gray
    pause
    exit 1
}

if (-not (Test-Path "node_modules")) {
    $c = Invoke-Npm @("install")
    if ($c -ne 0) { exit $c }
}

$code = Invoke-Npm @("run", "dev")
if ($code -ne 0) { exit $code }
