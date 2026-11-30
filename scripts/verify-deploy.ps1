# Post-deploy verification: home page and health endpoint
# Usage: powershell -ExecutionPolicy Bypass -File scripts\verify-deploy.ps1
#        powershell -ExecutionPolicy Bypass -File scripts\verify-deploy.ps1 -BaseUrl http://localhost:8090/Struts2Demo2

param(
    [string]$BaseUrl = "http://localhost:8090/Struts2Demo2"
)

$ErrorActionPreference = "Stop"
$failed = 0

Write-Host "[1/2] Check home page: $BaseUrl/"
try {
    $homeResp = Invoke-WebRequest -Uri "$BaseUrl/" -UseBasicParsing -TimeoutSec 10
    Write-Host "      HTTP $($homeResp.StatusCode)"
    if ($homeResp.StatusCode -ne 200) { $failed++ }
} catch {
    Write-Host "      FAILED: $($_.Exception.Message)"
    $failed++
}

Write-Host "[2/2] Check health endpoint: $BaseUrl/health"
try {
    $health = Invoke-RestMethod -Uri "$BaseUrl/health" -TimeoutSec 10
    Write-Host "      status=$($health.status) db=$($health.db) time=$($health.time)"
    if ($health.status -ne "UP") { $failed++ }
} catch {
    Write-Host "      FAILED: $($_.Exception.Message)"
    $failed++
}

if ($failed -eq 0) {
    Write-Host "PASS: application and database are available."
    exit 0
} else {
    Write-Host "FAIL: $failed check(s) failed. See Tomcat logs."
    exit 1
}
