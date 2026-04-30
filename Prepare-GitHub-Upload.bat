@echo off
REM Answer Fission — builds Answer-Fission-GitHub-Upload.zip on your Desktop (tracked files only).
REM Requires: Git repo here + COMMIT your changes first so git archive includes them.
REM See README: "Upload to GitHub without git push" + "Replace everything on GitHub".
title Answer Fission - Prepare GitHub Upload ZIP
cd /d "%~dp0"
echo.
echo  Answer Fission - GitHub upload pack
echo  Project root: %~dp0
echo.
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\prepare-github-upload.ps1"
echo.
pause
