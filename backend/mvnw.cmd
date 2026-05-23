@echo off
setlocal

set "BASE_DIR=%~dp0"
set "MVNW_VERSION=3.9.9"
set "MVNW_DISTS=%BASE_DIR%.mvn\wrapper\dists"
set "MVNW_HOME=%MVNW_DISTS%\apache-maven-%MVNW_VERSION%"
set "MVNW_BIN=%MVNW_HOME%\bin\mvn.cmd"
set "MVNW_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MVNW_VERSION%/apache-maven-%MVNW_VERSION%-bin.zip"

if not exist "%MVNW_BIN%" (
    if not exist "%MVNW_DISTS%" mkdir "%MVNW_DISTS%"
    powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $zip=Join-Path $env:MVNW_DISTS ('apache-maven-' + $env:MVNW_VERSION + '-bin.zip'); Invoke-WebRequest -Uri $env:MVNW_URL -OutFile $zip; Expand-Archive -Force -Path $zip -DestinationPath $env:MVNW_DISTS"
    if errorlevel 1 exit /b 1
)

"%MVNW_BIN%" %*
