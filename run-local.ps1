# Library_MS local launcher — starts Spring Boot (app opens the browser once when ready).
$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
$App = Join-Path $Root "LibraryManagementSystem\LibraryMS"

if (-not (Test-Path (Join-Path $App "pom.xml"))) {
    Write-Error "Could not find LibraryMS pom.xml under LibraryManagementSystem\LibraryMS"
}

Write-Host "Library_MS — starting from $App"
Write-Host "Browser will open once at http://127.0.0.1:8081/login when the app is ready."
Set-Location $App

mvn -DskipTests spring-boot:run "-Dspring-boot.run.jvmArguments=-Dserver.address=0.0.0.0"
