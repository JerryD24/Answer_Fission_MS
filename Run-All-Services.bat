@echo off
REM Answer Fission - starts MySQL (if installed), then Eureka, Main, Question, Answer, Review, Gateway, Frontend.
REM Pass the MySQL root password if it isn't 'root', e.g. set MYSQL_PWD=YourPwd before launching.
REM See README for full setup. One-time build: mvn clean install -DskipTests
title Answer Fission - Run All Services
cd /d "%~dp0"
echo.
echo  Answer Fission - starting MySQL + microservices + UI
echo  Repo root: %~dp0
echo.
if not "%MYSQL_PWD%"=="" (
  powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\run-all-services.ps1" -MySQLPassword "%MYSQL_PWD%"
) else (
  powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\run-all-services.ps1"
)
echo.
pause
