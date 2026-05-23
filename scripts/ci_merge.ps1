<#
  CI Merge helper

  Usage:
    .\scripts\ci_merge.ps1 -Branch feature/my-feature [-MergeDevelop]

  What it does:
  - Fetch remote refs
  - Checkout and update `master`
  - Run frontend build (`npm install` + `npm run build`) if frontend exists
  - Run backend tests using `./mvnw` or `mvn` if present
  - If tests/builds pass, merge the feature branch into `master`, push
  - Optionally merge `master` into `develop` after validating again

  This ensures we run the local checks before any merge to `master` or `develop`.
#>

param(
  [Parameter(Mandatory=$true)][string]$Branch,
  [switch]$MergeDevelop
)

Set-StrictMode -Version Latest

function Fail([string]$msg){
  Write-Host "ERROR: $msg" -ForegroundColor Red
  exit 1
}

Write-Host "Starting CI merge for branch: $Branch"

# Detect if remote 'origin' exists
$originUrl = git remote get-url origin 2>$null
if ($LASTEXITCODE -ne 0) {
  Write-Host "Remote 'origin' not configured. Remote pull/push steps will be skipped."
  $hasOrigin = $false
} else {
  Write-Host "Remote 'origin' found: $originUrl"
  $hasOrigin = $true
}

if ($hasOrigin) {
  git fetch --all
  if ($LASTEXITCODE -ne 0) { Fail 'git fetch failed' }
} else {
  Write-Host "Skipping git fetch because no origin remote is configured."
}

# ensure master is up-to-date
git checkout master
if ($LASTEXITCODE -ne 0) { Fail 'checkout master failed' }
if ($hasOrigin) {
  git pull --ff-only origin master
  if ($LASTEXITCODE -ne 0) { Fail 'pull master failed (resolve conflicts manually)' }
} else {
  Write-Host "Skipping pull from origin/master (no origin remote). Proceeding with local branch state."
}

# verify branch exists
git show-ref --verify --quiet "refs/heads/$Branch"
if ($LASTEXITCODE -ne 0) { Fail("Branch $Branch not found locally. Create or fetch it first.") }

# Run frontend build if frontend folder exists
if (Test-Path -Path "frontend/package.json"){
  Write-Host "Found frontend; installing and building..."
  Push-Location frontend
  npm install
  if ($LASTEXITCODE -ne 0) { Pop-Location; Fail 'npm install failed' }
  npm run build
  if ($LASTEXITCODE -ne 0) { Pop-Location; Fail 'frontend build failed' }
  Pop-Location
} else {
  Write-Host "No frontend found; skipping frontend build"
}

# Run backend tests if backend Maven wrapper or mvn exists
$mvnw = Test-Path -Path "backend/mvnw"
$mvn = (Get-Command mvn -ErrorAction SilentlyContinue) -ne $null
if (Test-Path -Path "backend/pom.xml"){
  Write-Host "Found backend pom.xml; running tests"
  Push-Location backend
  if ($mvnw){
    Write-Host "Using ./mvnw test"
    ./mvnw -q test
    if ($LASTEXITCODE -ne 0) { Pop-Location; Fail 'backend tests failed (mvnw)' }
  } elseif ($mvn){
    Write-Host "Using mvn test"
    mvn -q -DskipTests=false test
    if ($LASTEXITCODE -ne 0) { Pop-Location; Fail 'backend tests failed (mvn)' }
  } else {
    Pop-Location
    Fail 'Maven not found. Install Maven or include mvnw in backend to run tests.'
  }
  Pop-Location
} else {
  Write-Host "No backend found; skipping backend tests"
}

# Merge into master
Write-Host "Merging $Branch into master"
git merge --no-ff --no-edit $Branch
if ($LASTEXITCODE -ne 0) { Fail 'merge into master failed (resolve conflicts manually)' }
if ($hasOrigin) {
  git push origin master
  if ($LASTEXITCODE -ne 0) { Fail 'push to origin/master failed' }
} else {
  Write-Host "No 'origin' remote configured; skipping push to origin/master. Merge applied locally."
}

if ($MergeDevelop){
  Write-Host "Merging master into develop (validation step)"
  git checkout develop
  if ($LASTEXITCODE -ne 0) { Fail 'checkout develop failed' }
  git pull --ff-only origin develop
  if ($LASTEXITCODE -ne 0) { Fail 'pull develop failed' }

  # run validations again on develop state
  if (Test-Path -Path "frontend/package.json"){
    Push-Location frontend
    npm install
    if ($LASTEXITCODE -ne 0) { Pop-Location; Fail 'npm install failed (develop validation)' }
    npm run build
    if ($LASTEXITCODE -ne 0) { Pop-Location; Fail 'frontend build failed (develop validation)' }
    Pop-Location
  }

  if (Test-Path -Path "backend/pom.xml"){
    Push-Location backend
    if ($mvnw){
      ./mvnw -q test
      if ($LASTEXITCODE -ne 0) { Pop-Location; Fail 'backend tests failed (develop validation mvnw)' }
    } else {
      mvn -q -DskipTests=false test
      if ($LASTEXITCODE -ne 0) { Pop-Location; Fail 'backend tests failed (develop validation mvn)' }
    }
    Pop-Location
  }

  Write-Host "Merging master into develop"
  git merge --no-ff --no-edit master
  if ($LASTEXITCODE -ne 0) { Fail 'merge master->develop failed' }
  if ($hasOrigin) {
    git push origin develop
    if ($LASTEXITCODE -ne 0) { Fail 'push to origin/develop failed' }
  } else {
    Write-Host "No 'origin' remote configured; skipping push to origin/develop. Merge applied locally."
  }
}

Write-Host "CI merge completed successfully." -ForegroundColor Green
