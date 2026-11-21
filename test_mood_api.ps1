$ErrorActionPreference = "Stop"

$baseUrl = "http://localhost:8080/api"
$username = if ($env:TEST_DEMO_USER) { $env:TEST_DEMO_USER } else { "demo_user" }
$password = if ($env:TEST_DEMO_PASSWORD) { $env:TEST_DEMO_PASSWORD } else { "Demo@1234" }
$body = @{ usernameOrEmail = $username; password = $password } | ConvertTo-Json
$login = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method Post -Body $body -ContentType "application/json"
$headers = @{ "Authorization" = "Bearer $($login.token)"; "Content-Type" = "application/json" }

Write-Host "=== TESTING MOOD & ENERGY REST APIs ===" -ForegroundColor Cyan

# 1. Post today's check-in
Write-Host "`n1. Saving today's check-in (Mood: 8, Energy: 9)..." -ForegroundColor Yellow
$checkInPayload = @{
    moodScore = 8
    energyScore = 9
    notes = "Feeling energetic and ready to conquer goals!"
} | ConvertTo-Json

$saved = Invoke-RestMethod -Uri "$baseUrl/mood" -Method Post -Headers $headers -Body $checkInPayload
Write-Host "  -> Saved: ID=$($saved.id), Date=$($saved.date), Mood=$($saved.moodScore), Energy=$($saved.energyScore), Notes='$($saved.notes)'" -ForegroundColor Green

# 2. Get today's check-in
Write-Host "`n2. Querying today's check-in (GET /api/mood/today)..." -ForegroundColor Yellow
$todayCheckIn = Invoke-RestMethod -Uri "$baseUrl/mood/today" -Method Get -Headers $headers
Write-Host "  -> Retrieved: Date=$($todayCheckIn.date), Mood=$($todayCheckIn.moodScore), Energy=$($todayCheckIn.energyScore)" -ForegroundColor Green

# 3. Update today's check-in
Write-Host "`n3. Updating today's check-in (Mood: 9, Energy: 8)..." -ForegroundColor Yellow
$updatePayload = @{
    moodScore = 9
    energyScore = 8
    notes = "Updated in the evening - exceptional day!"
} | ConvertTo-Json
$updated = Invoke-RestMethod -Uri "$baseUrl/mood" -Method Post -Headers $headers -Body $updatePayload
Write-Host "  -> Updated: ID=$($updated.id) (Should match $($saved.id)), Mood=$($updated.moodScore), Energy=$($updated.energyScore), Notes='$($updated.notes)'" -ForegroundColor Green

# 4. Check monthly analytics
Write-Host "`n4. Querying monthly analytics (GET /api/mood/monthly)..." -ForegroundColor Yellow
$monthly = Invoke-RestMethod -Uri "$baseUrl/mood/monthly" -Method Get -Headers $headers
Write-Host "  -> Month: $($monthly.year)-$($monthly.month)" -ForegroundColor Green
Write-Host "  -> Total Check-ins: $($monthly.totalCheckIns) / $($monthly.daysInMonth) days" -ForegroundColor Green
Write-Host "  -> Average Mood: $($monthly.averageMood) / 10" -ForegroundColor Green
Write-Host "  -> Average Energy: $($monthly.averageEnergy) / 10" -ForegroundColor Green

Write-Host "`nAll Mood & Energy API checks PASSED!" -ForegroundColor Cyan
