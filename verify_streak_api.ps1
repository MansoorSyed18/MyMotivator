$ErrorActionPreference = "Stop"
$username = if ($env:TEST_DEMO_USER) { $env:TEST_DEMO_USER } else { "demo_user" }
$password = if ($env:TEST_DEMO_PASSWORD) { $env:TEST_DEMO_PASSWORD } else { "Demo@1234" }
$body = @{ usernameOrEmail = $username; password = $password } | ConvertTo-Json
$login = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" -Method Post -Body $body -ContentType "application/json"
$headers = @{ "Authorization" = "Bearer $($login.token)" }
$streak = Invoke-RestMethod -Uri "http://localhost:8080/api/streaks" -Method Get -Headers $headers

Write-Host "=== STREAK API TEST RESULTS ===" -ForegroundColor Cyan
Write-Host "Current Streak: $($streak.currentStreak)" -ForegroundColor Yellow
Write-Host "Longest Streak: $($streak.longestStreak)" -ForegroundColor Yellow
Write-Host "Streak Active Today: $($streak.streakActiveToday)" -ForegroundColor Yellow
Write-Host "Last Completed Date: $($streak.lastCompletedDate)" -ForegroundColor Yellow
Write-Host "Summary Message: $($streak.summaryMessage)" -ForegroundColor Green
Write-Host "Heatmap Days Count: $($streak.heatmapDays.Count)" -ForegroundColor Green
Write-Host "Yearly Density Count: $($streak.yearlyDensity.Count)" -ForegroundColor Green
Write-Host "Total Completed Tasks: $($streak.totalCompletedTasks)" -ForegroundColor Green
Write-Host "Total Scheduled Tasks: $($streak.totalScheduledTasks)" -ForegroundColor Green
Write-Host "`nSample Heatmap Day (First cell):"
$first = $streak.heatmapDays[0]
Write-Host "  Date: $($first.date) | Total: $($first.totalCount) | Completed: $($first.completedCount) | Level: $($first.densityLevel)"
Write-Host "Sample Heatmap Day (Today):"
$todayCell = $streak.heatmapDays | Where-Object { $_.isToday -eq $true }
if ($todayCell) {
    Write-Host "  Date: $($todayCell.date) | Total: $($todayCell.totalCount) | Completed: $($todayCell.completedCount) | Level: $($todayCell.densityLevel) | Qualified: $($todayCell.qualified)"
}
