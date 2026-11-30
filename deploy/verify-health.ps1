# 部署后一条命令验证：应用是否起来 + 数据库是否连得上
# 用法：powershell -ExecutionPolicy Bypass -File deploy\verify-health.ps1 -Base http://localhost:8080/gameplay

param(
    [string]$Base = "http://localhost:8080/gameplay"
)

$url = "$Base/health"
Write-Host "GET $url"
try {
    $resp = Invoke-WebRequest $url -UseBasicParsing -TimeoutSec 10
    Write-Host ("HTTP {0}" -f $resp.StatusCode)
    Write-Host $resp.Content
    if ($resp.Content -match "UP") {
        Write-Host "RESULT: PASS"
        exit 0
    }
    Write-Host "RESULT: FAIL (应用启动但数据库不可用)"
    exit 1
} catch {
    Write-Host ("RESULT: FAIL ({0})" -f $_.Exception.Message)
    exit 1
}
