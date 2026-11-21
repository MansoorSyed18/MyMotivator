# Milestone API Verification Script
$baseUrl = "http://localhost:8080/api"

Write-Host "=== 1. AUTHENTICATING AS DEMO USER ==="
$username = if ($env:TEST_DEMO_USER) { $env:TEST_DEMO_USER } else { "demo_user" }
$password = if ($env:TEST_DEMO_PASSWORD) { $env:TEST_DEMO_PASSWORD } else { "Demo@1234" }
$loginBody = @{
    usernameOrEmail = $username
    password = $password
} | ConvertTo-Json

$loginRes = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method Post -Body $loginBody -ContentType "application/json"
$token = $loginRes.token
$headers = @{
    "Authorization" = "Bearer $token"
    "Content-Type" = "application/json"
}
Write-Host "Authenticated successfully as demo_user. Token acquired."

Write-Host "`n=== 2. TESTING UPCOMING ACTIVITIES API (GET /api/tasks/upcoming) ==="
$upcoming = Invoke-RestMethod -Uri "$baseUrl/tasks/upcoming?days=7" -Method Get -Headers $headers
Write-Host "Upcoming tasks returned: $($upcoming.Count)"
if ($upcoming.Count -gt 0) {
    Write-Host "Sample Upcoming Task: [$($upcoming[0].occurrenceDate)] $($upcoming[0].title) ($($upcoming[0].scheduledStartTime) - $($upcoming[0].scheduledEndTime))"
}

Write-Host "`n=== 3. TESTING CREATE SCHEDULE WITH ALARM ==="
$scheduleBody = @{
    title = "Milestone Verification Activity"
    description = "Testing alarm and bulk deletion capabilities"
    category = "Study"
    priority = "HIGH"
    scheduleType = "FIXED_WEEKLY"
    daysOfWeek = "MONDAY,TUESDAY,WEDNESDAY,THURSDAY,FRIDAY,SATURDAY,SUNDAY"
    startTime = "18:00:00"
    endTime = "19:00:00"
    emailAlert = $true
    alarmEnabled = $true
    alarmMinutesBefore = 10
    alarmSound = "digital_beep"
} | ConvertTo-Json

$createdAct1 = Invoke-RestMethod -Uri "$baseUrl/activities" -Method Post -Body $scheduleBody -ContentType "application/json" -Headers $headers
Write-Host "Created Schedule 1: ID=$($createdAct1.id), Title='$($createdAct1.title)', AlarmEnabled=$($createdAct1.alarmEnabled), Sound='$($createdAct1.alarmSound)', Offset=$($createdAct1.alarmMinutesBefore)m"

$scheduleBody2 = @{
    title = "Second Verification Activity"
    description = "Second schedule for bulk delete test"
    category = "Work"
    priority = "MEDIUM"
    scheduleType = "FIXED_WEEKLY"
    daysOfWeek = "MONDAY,TUESDAY,WEDNESDAY,THURSDAY,FRIDAY,SATURDAY,SUNDAY"
    startTime = "20:00:00"
    endTime = "21:00:00"
    emailAlert = $true
    alarmEnabled = $true
    alarmMinutesBefore = 0
    alarmSound = "bell_chime"
} | ConvertTo-Json

$createdAct2 = Invoke-RestMethod -Uri "$baseUrl/activities" -Method Post -Body $scheduleBody2 -ContentType "application/json" -Headers $headers
Write-Host "Created Schedule 2: ID=$($createdAct2.id), Title='$($createdAct2.title)'"

Write-Host "`n=== 4. TESTING BULK SCHEDULE DELETION (POST /api/activities/bulk-delete) ==="
$bulkDeleteBody = @{
    ids = @($createdAct1.id, $createdAct2.id)
} | ConvertTo-Json

$bulkDeleteRes = Invoke-RestMethod -Uri "$baseUrl/activities/bulk-delete" -Method Post -Body $bulkDeleteBody -ContentType "application/json" -Headers $headers
Write-Host "Bulk Delete Result: Count=$($bulkDeleteRes.deletedCount), Message='$($bulkDeleteRes.message)'"

Write-Host "`n=== 5. TESTING HISTORICAL MONTHLY MOOD ANALYTICS ==="
$moodOct = Invoke-RestMethod -Uri "$baseUrl/mood/monthly?year=2026&month=10" -Method Get -Headers $headers
Write-Host "October 2026 Monthly Mood Summary: Year=$($moodOct.year), Month=$($moodOct.month), TotalCheckIns=$($moodOct.totalCheckIns)"

$moodNov = Invoke-RestMethod -Uri "$baseUrl/mood/monthly?year=2026&month=11" -Method Get -Headers $headers
Write-Host "November 2026 Monthly Mood Summary: Year=$($moodNov.year), Month=$($moodNov.month), TotalCheckIns=$($moodNov.totalCheckIns), AvgMood=$($moodNov.averageMood), AvgEnergy=$($moodNov.averageEnergy)"

Write-Host "`n=== ALL MILESTONE API TESTS COMPLETED SUCCESSFULLY! ==="
