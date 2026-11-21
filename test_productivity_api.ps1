$ErrorActionPreference = "Stop"

$baseUrl = "http://localhost:8080/api"
$username = if ($env:TEST_DEMO_USER) { $env:TEST_DEMO_USER } else { "demo_user" }
$password = if ($env:TEST_DEMO_PASSWORD) { $env:TEST_DEMO_PASSWORD } else { "Demo@1234" }
$body = @{ usernameOrEmail = $username; password = $password } | ConvertTo-Json
$login = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method Post -Body $body -ContentType "application/json"
$headers = @{ "Authorization" = "Bearer $($login.token)"; "Content-Type" = "application/json" }

Write-Host "=== TESTING PRODUCTIVITY INTELLIGENCE API ===" -ForegroundColor Cyan

# 1. Weekly Productivity
Write-Host "`n1. Testing GET /api/analytics/productivity?period=weekly..." -ForegroundColor Yellow
$weekly = Invoke-RestMethod -Uri "$baseUrl/analytics/productivity?period=weekly" -Method Get -Headers $headers

Write-Host "  -> Period: $($weekly.period) ($($weekly.startDate) to $($weekly.endDate))" -ForegroundColor Green
Write-Host "  -> Total Scheduled: $($weekly.totalScheduled)" -ForegroundColor Green
Write-Host "  -> Total Completed: $($weekly.totalCompleted)" -ForegroundColor Green
Write-Host "  -> Overall Completion Rate: $($weekly.overallCompletionRate)%" -ForegroundColor Green
Write-Host "  -> Best Time Period: $($weekly.bestTimePeriod)" -ForegroundColor Green
Write-Host "  -> Lowest Time Period: $($weekly.lowestTimePeriod)" -ForegroundColor Green
Write-Host "  -> Has Enough Data: $($weekly.hasEnoughData)" -ForegroundColor Green
Write-Host "  -> Coverage Summary: $($weekly.dataCoverageSummary)" -ForegroundColor Green

Write-Host "`nTime Windows:" -ForegroundColor Yellow
foreach ($w in $weekly.timeWindows) {
    Write-Host "  * $($w.windowName) ($($w.timeRange)): $($w.totalCompleted)/$($w.totalScheduled) ($($w.completionRate)%) [Best: $($w.isBest), Lowest: $($w.isLowest)]"
}

Write-Host "`nConsistency & Previous Comparison:" -ForegroundColor Yellow
Write-Host "  * Current Streak: $($weekly.consistency.currentStreak) days"
Write-Host "  * Longest Streak: $($weekly.consistency.longestStreak) days"
Write-Host "  * Period Rate: $($weekly.consistency.periodConsistencyRate)%"
Write-Host "  * Previous Period Rate: $($weekly.consistency.previousPeriodConsistencyRate)%"
Write-Host "  * Change: $($weekly.consistency.changePercentage)%"
Write-Host "  * Trend Direction: $($weekly.consistency.trendDirection)"

Write-Host "`nMood & Energy Correlation:" -ForegroundColor Yellow
Write-Host "  * Sufficient Mood Data: $($weekly.moodEnergyCorrelation.hasSufficientMoodData)"
Write-Host "  * Insight: $($weekly.moodEnergyCorrelation.correlationInsight)"

Write-Host "`nGenerated Insights ($($weekly.insights.Count)):" -ForegroundColor Yellow
foreach ($i in $weekly.insights) {
    Write-Host "  * [$($i.type)] $($i.title) - $($i.message)" -ForegroundColor Cyan
    Write-Host "    Explanation: $($i.explanation)" -ForegroundColor Gray
}

# 2. Monthly Productivity
Write-Host "`n2. Testing GET /api/analytics/productivity?period=monthly..." -ForegroundColor Yellow
$monthly = Invoke-RestMethod -Uri "$baseUrl/analytics/productivity?period=monthly" -Method Get -Headers $headers
Write-Host "  -> Period: $($monthly.period) ($($monthly.startDate) to $($monthly.endDate))" -ForegroundColor Green
Write-Host "  -> Total Scheduled: $($monthly.totalScheduled)" -ForegroundColor Green
Write-Host "  -> Overall Completion Rate: $($monthly.overallCompletionRate)%" -ForegroundColor Green
Write-Host "  -> Daily Trend Data Points: $($monthly.dailyTrends.Count)" -ForegroundColor Green
Write-Host "  -> Insights Generated: $($monthly.insights.Count)" -ForegroundColor Green

Write-Host "`nProductivity Intelligence API Test COMPLETED SUCCESSFULLY!" -ForegroundColor Green
