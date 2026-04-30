# Answer Fission - start MySQL (if installed), then all Spring Boot services + frontend.
# Each service opens in its own PowerShell window.
param(
    [switch]$SkipFrontend,
    [switch]$SkipMySQL,
    [string]$MySQLPassword = "root",
    [int]$DelayAfterEurekaSeconds = 8
)

$ErrorActionPreference = "Stop"
$RepoRoot = Resolve-Path (Join-Path $PSScriptRoot "..")

$pomPath = Join-Path $RepoRoot "pom.xml"
if (-not (Test-Path -LiteralPath $pomPath)) {
    Write-Host "No pom.xml at $RepoRoot - run this from the Answer Fission project root." -ForegroundColor Red
    exit 1
}

if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
    Write-Host "Maven (mvn) not found in PATH. Install Maven and reopen the terminal." -ForegroundColor Red
    Write-Host "Then run from repo root once: mvn clean install -DskipTests"
    exit 1
}

function Start-MySQL {
    param([string]$Password)
    Write-Host "[MySQL] Checking Windows service..."

    $svc = Get-Service -Name "MySQL*" -ErrorAction SilentlyContinue | Select-Object -First 1
    if (-not $svc) {
        Write-Warning "[MySQL] No MySQL Windows service found. Install MySQL or run it manually, then rerun."
        return $false
    }

    Write-Host "[MySQL] Service: $($svc.Name) (status: $($svc.Status))"
    if ($svc.Status -ne "Running") {
        try {
            Start-Service -Name $svc.Name
            Write-Host "[MySQL] Service started."
        } catch {
            Write-Warning "[MySQL] Could not start '$($svc.Name)' (need admin?). Start it manually via services.msc."
            return $false
        }
    } else {
        Write-Host "[MySQL] Already running."
    }

    $mysqlExe = Get-ChildItem "C:\Program Files\MySQL" -Recurse -Filter "mysql.exe" -ErrorAction SilentlyContinue |
                Sort-Object FullName -Descending | Select-Object -First 1 -ExpandProperty FullName
    if (-not $mysqlExe) {
        Write-Warning "[MySQL] mysql.exe not found under 'C:\Program Files\MySQL'. Skipping DB auto-create."
        return $true
    }

    $sql = @"
CREATE DATABASE IF NOT EXISTS main_db;
CREATE DATABASE IF NOT EXISTS question_db;
CREATE DATABASE IF NOT EXISTS answer_db;
CREATE DATABASE IF NOT EXISTS review_db;
"@
    Write-Host "[MySQL] Ensuring databases exist (using user 'root', password from -MySQLPassword)..."
    try {
        $sql | & $mysqlExe -u root "--password=$Password" 2>$null
        if ($LASTEXITCODE -eq 0) {
            Write-Host "[MySQL] Databases ready: main_db, question_db, answer_db, review_db."
        } else {
            Write-Warning "[MySQL] Could not auto-create databases (wrong password? try -MySQLPassword)."
            Write-Warning "         Run once manually:  & '$mysqlExe' -u root -p   then run the CREATE DATABASE statements (see README Step 3)."
        }
    } catch {
        Write-Warning "[MySQL] mysql.exe call failed: $($_.Exception.Message)"
    }
    return $true
}

function Start-ServiceWindow {
    param([string]$ModuleName, [string]$DisplayName)
    $dir = Join-Path $RepoRoot $ModuleName
    if (-not (Test-Path -LiteralPath $dir)) {
        Write-Warning "Missing folder: $dir"
        return
    }
    $cmd = "Set-Location -LiteralPath '$dir'; Write-Host '=== Answer Fission | $DisplayName ===' -ForegroundColor Cyan; mvn spring-boot:run"
    Start-Process powershell -ArgumentList "-NoExit", "-Command", $cmd
}

Write-Host ""
Write-Host "Answer Fission - launch order: MySQL, Eureka, domain services, Gateway, UI." -ForegroundColor Gray
Write-Host "Build once before first run:  mvn clean install -DskipTests" -ForegroundColor Gray
Write-Host ""
Write-Host "Repo: $RepoRoot"
Write-Host ""

if (-not $SkipMySQL) {
    Start-MySQL -Password $MySQLPassword | Out-Null
    Write-Host ""
}

Write-Host "Opening one window per service (close a window to stop that service)."
Write-Host ""

Start-ServiceWindow "eureka-server" "Eureka (8761)"
Start-Sleep -Seconds $DelayAfterEurekaSeconds

Start-ServiceWindow "main-service" "Main (8081)"
Start-Sleep -Seconds 2
Start-ServiceWindow "question-service" "Question (8082)"
Start-Sleep -Seconds 2
Start-ServiceWindow "answer-service" "Answer (8083)"
Start-Sleep -Seconds 2
Start-ServiceWindow "review-service" "Review (8084)"
Start-Sleep -Seconds 2
Start-ServiceWindow "api-gateway" "API Gateway (8080)"

if (-not $SkipFrontend) {
    Start-Sleep -Seconds 3
    $startFe = Join-Path $RepoRoot "scripts\start-frontend.ps1"
    Start-Process powershell -ArgumentList "-NoExit", "-File", $startFe
}

Write-Host ""
Write-Host "Done. Check Eureka http://localhost:8761 then open http://localhost:3000 (Node/npm required for UI)." -ForegroundColor Green
Write-Host "Backend only next time:  powershell -File scripts\run-all-services.ps1 -SkipFrontend"
Write-Host "Skip MySQL auto-start:   powershell -File scripts\run-all-services.ps1 -SkipMySQL"
Write-Host "Different password:      powershell -File scripts\run-all-services.ps1 -MySQLPassword 'YourPwd'"
Write-Host ""
