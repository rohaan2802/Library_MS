# Keep LibraryMS live demo awake (Alwaysdata MySQL ping + SnapDeploy HTTP).
# Preferred interval: every 5 minutes (Windows Task Scheduler) — backup if GitHub cron delays.
#
# Register once (PowerShell):
#   $script = "C:\Users\CodeTech\Desktop\Library-MS\scripts\keep-demo-awake.ps1"
#   $action = New-ScheduledTaskAction -Execute "powershell.exe" -Argument "-NoProfile -ExecutionPolicy Bypass -File `"$script`""
#   $trigger = New-ScheduledTaskTrigger -Once -At (Get-Date) -RepetitionInterval (New-TimeSpan -Minutes 5) -RepetitionDuration ([TimeSpan]::MaxValue)
#   Register-ScheduledTask -TaskName "LibraryMS-KeepAwake" -Action $action -Trigger $trigger -Description "Ping Alwaysdata + SnapDeploy every 5 minutes"

$ErrorActionPreference = "Continue"

# --- Alwaysdata MySQL (edit if account/DB changes) ---
$DbHost = "mysql-rohaan2802.alwaysdata.net"
$DbPort = 3306
$DbUser = "rohaan2802"
$DbName = "rohaan2802_libraryms"
# Prefer env var so password is not stored in git:
#   [System.Environment]::SetEnvironmentVariable("ALWAYSDATA_MYSQL_PASSWORD", "your-password", "User")
$DbPassword = $env:ALWAYSDATA_MYSQL_PASSWORD
if (-not $DbPassword) {
    Write-Host "Set user env ALWAYSDATA_MYSQL_PASSWORD first, then re-run."
    exit 1
}

$SnapUrl = if ($env:SNAPDEPLOY_URL) { $env:SNAPDEPLOY_URL.TrimEnd("/") } else { "https://libraryms-0899b.containers.snapdeploy.app" }

$mysql = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
if (-not (Test-Path $mysql)) {
    $mysql = (Get-Command mysql -ErrorAction SilentlyContinue)?.Source
}

Write-Host "$(Get-Date -Format o) ping SnapDeploy $SnapUrl"
try {
    $r = Invoke-WebRequest -Uri "$SnapUrl/actuator/health" -TimeoutSec 90 -UseBasicParsing
    Write-Host "health $($r.StatusCode)"
} catch {
    try {
        $r2 = Invoke-WebRequest -Uri "$SnapUrl/login" -TimeoutSec 90 -UseBasicParsing
        Write-Host "login $($r2.StatusCode)"
    } catch {
        Write-Host "SnapDeploy still down: $($_.Exception.Message)"
    }
}

if ($mysql) {
    Write-Host "ping Alwaysdata $DbHost:$DbPort/$DbName"
    $env:MYSQL_PWD = $DbPassword
    & $mysql -h $DbHost -P $DbPort -u $DbUser --ssl-mode=PREFERRED --connect-timeout=20 $DbName -e "SELECT 1 AS keep_awake, NOW() AS checked_at;"
    $code = $LASTEXITCODE
    Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue
    if ($code -eq 0) { Write-Host "Alwaysdata OK" } else { Write-Host "Alwaysdata failed exit=$code (check Remote access + password)" }
} else {
    Write-Host "mysql.exe not found — install MySQL client or fix path"
}
