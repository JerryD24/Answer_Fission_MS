# Answer Fission - ZIP for GitHub web upload (tracked files only via git archive).
# Matches README: "Upload to GitHub without git push" / Option C under "Replace everything on GitHub".
$ErrorActionPreference = "Stop"
$RepoRoot = Resolve-Path (Join-Path $PSScriptRoot "..")
Set-Location $RepoRoot

if (-not (Test-Path (Join-Path $RepoRoot ".git"))) {
    Write-Host ""
    Write-Host "No .git folder here. Clone or init Git first, or download ZIP from GitHub instead." -ForegroundColor Red
    Write-Host "Repo root expected: $RepoRoot"
    exit 1
}

$dirty = git status --porcelain 2>$null
if ($dirty) {
    Write-Host ""
    Write-Host "WARNING: You have uncommitted changes. They will NOT be in the ZIP." -ForegroundColor Yellow
    Write-Host 'To include them, run:  git add -A  ;  git commit -m "Your message"'
    Write-Host ""
}

$desktop = [Environment]::GetFolderPath("Desktop")
$out = Join-Path $desktop "Answer-Fission-GitHub-Upload.zip"
if (Test-Path $out) {
    Remove-Item $out -Force
}

& git archive --format=zip -o $out HEAD
if ($LASTEXITCODE -ne 0) {
    Write-Host "git archive failed. Install Git for Windows and commit at least once." -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "Created: $out" -ForegroundColor Green
Write-Host ""
Write-Host "Next (see README):"
Write-Host "  1. Extract the ZIP."
Write-Host "  2. https://github.com/JerryD24/Answer_Fission_MS  -> Add file -> Upload files"
Write-Host "  3. Drag everything INSIDE the extracted folder (not the .zip file)."
Write-Host "  4. For a clean repo, delete/recreate the repo first (README: Replace everything on GitHub)."
Write-Host ""
