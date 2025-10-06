Write-Host "Stopping backend..." -ForegroundColor Yellow

# Find and kill all Java processes on port 7070
$processes = netstat -ano | findstr :7070 | findstr LISTENING
if ($processes) {
    foreach ($line in $processes) {
        $parts = $line -split '\s+'
        $pid = $parts[-1]
        if ($pid -match '^\d+$') {
            Write-Host "Killing process $pid" -ForegroundColor Red
            taskkill /F /PID $pid 2>$null
        }
    }
}

Write-Host "Waiting 2 seconds..." -ForegroundColor Yellow
Start-Sleep -Seconds 2

Write-Host "Starting backend..." -ForegroundColor Green
Write-Host "Backend console will open in a new window" -ForegroundColor Cyan
Write-Host "Watch for DEBUG messages to trace execution" -ForegroundColor Cyan

Set-Location E:\javalin\backend
Start-Process powershell -ArgumentList "-NoExit", "-Command", "Write-Host 'Job Platform Backend' -ForegroundColor Green; Write-Host 'Watch for SQL queries and DEBUG messages below' -ForegroundColor Cyan; Write-Host ''; mvn exec:java -Dexec.mainClass='com.jobplatform.App'"

Write-Host ""
Write-Host "Backend starting..." -ForegroundColor Green
Write-Host "Give it 10 seconds to fully start" -ForegroundColor Yellow
Write-Host ""
Write-Host "Then test with: curl http://localhost:7070/api/jobs" -ForegroundColor Cyan
Write-Host "Or open: http://localhost:3000" -ForegroundColor Cyan
