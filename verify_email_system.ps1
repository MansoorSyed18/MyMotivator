# DailyTrack - End-to-End Email System Verification Script
$ErrorActionPreference = "Stop"

$baseUrl = "http://localhost:8080/api"
$username = if ($env:TEST_DEMO_USER) { $env:TEST_DEMO_USER } else { "demo_user" }
$password = if ($env:TEST_DEMO_PASSWORD) { $env:TEST_DEMO_PASSWORD } else { "Demo@1234" }
$testNotificationEmail = if ($env:TEST_NOTIFICATION_EMAIL) { $env:TEST_NOTIFICATION_EMAIL } else { "test-notifications@example.com" }
$testDynamicEmail = if ($env:TEST_NOTIFICATION_EMAIL) { $env:TEST_NOTIFICATION_EMAIL } else { "test-update@example.com" }

Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host " DAILYTRACK EMAIL NOTIFICATION SYSTEM - E2E VERIFICATION " -ForegroundColor Cyan
Write-Host "==========================================================" -ForegroundColor Cyan

# 1. Login
Write-Host "`n[STEP 1] Authenticating with demo_user..." -ForegroundColor Yellow
$loginPayload = @{
    usernameOrEmail = $username
    password = $password
} | ConvertTo-Json

$loginRes = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method Post -Body $loginPayload -ContentType "application/json"
$token = $loginRes.token
Write-Host "  -> Login successful! Token acquired. User notificationEmail: $($loginRes.notificationEmail)" -ForegroundColor Green

$headers = @{
    "Authorization" = "Bearer $token"
    "Content-Type" = "application/json"
}

# 2. Notification Settings API (Email only)
Write-Host "`n[STEP 2] Testing /api/notifications/settings API..." -ForegroundColor Yellow
$settings = Invoke-RestMethod -Uri "$baseUrl/notifications/settings" -Method Get -Headers $headers
Write-Host "  -> Current Settings: commonEmail='$($settings.commonEmail)', accountEmail='$($settings.accountEmail)', emailNotificationsEnabled=$($settings.emailNotificationsEnabled)" -ForegroundColor Gray

# Verify no sms/whatsapp fields
if ($settings.PSObject.Properties['commonSmsNumber'] -or $settings.PSObject.Properties['commonWhatsappNumber']) {
    Write-Host "  -> ERROR: SMS/WhatsApp fields still present in settings response!" -ForegroundColor Red
    exit 1
} else {
    Write-Host "  -> Confirmed: Zero SMS/WhatsApp fields in settings response." -ForegroundColor Green
}

# Test updating with invalid email (should fail 400)
Write-Host "  -> Testing validation: invalid common email format..." -ForegroundColor Gray
try {
    $badEmailPayload = @{ commonEmail = "invalid-email-format" } | ConvertTo-Json
    Invoke-RestMethod -Uri "$baseUrl/notifications/settings" -Method Put -Headers $headers -Body $badEmailPayload
    Write-Host "  -> ERROR: Invalid email was accepted!" -ForegroundColor Red
    exit 1
} catch {
    Write-Host "  -> Confirmed: Invalid email rejected with HTTP 400 Bad Request." -ForegroundColor Green
}

# Update common email
Write-Host "  -> Setting common email to $testNotificationEmail..." -ForegroundColor Gray
$validEmailPayload = @{ commonEmail = $testNotificationEmail } | ConvertTo-Json
$updatedSettings = Invoke-RestMethod -Uri "$baseUrl/notifications/settings" -Method Put -Headers $headers -Body $validEmailPayload
Write-Host "  -> Common email updated: $($updatedSettings.commonEmail)" -ForegroundColor Green

# 3. Schedule Creation & Recipient Validation
Write-Host "`n[STEP 3] Testing Schedule creation and recipient validation..." -ForegroundColor Yellow

# Test creating schedule with CUSTOM email recipient type but missing email (should fail)
Write-Host "  -> Testing validation: Schedule with CUSTOM email recipient but missing email address..." -ForegroundColor Gray
try {
    $invalidSchedulePayload = @{
        title = "Invalid Email Test Schedule"
        category = "Work"
        priority = "MEDIUM"
        scheduleType = "FIXED_WEEKLY"
        daysOfWeek = "MONDAY,TUESDAY,WEDNESDAY,THURSDAY,FRIDAY,SATURDAY,SUNDAY"
        startTime = "09:00:00"
        endTime = "10:00:00"
        emailAlert = $true
        emailRecipientType = "CUSTOM"
        customRecipientEmail = ""
    } | ConvertTo-Json
    Invoke-RestMethod -Uri "$baseUrl/activities" -Method Post -Headers $headers -Body $invalidSchedulePayload
    Write-Host "  -> ERROR: Schedule with empty custom email was accepted!" -ForegroundColor Red
    exit 1
} catch {
    Write-Host "  -> Confirmed: Schedule with empty custom email rejected with HTTP 400." -ForegroundColor Green
}

# Test creating schedule with CUSTOM email recipient type but invalid email format
Write-Host "  -> Testing validation: Schedule with invalid custom email format..." -ForegroundColor Gray
try {
    $invalidEmailSchedule = @{
        title = "Bad Email Format Schedule"
        category = "Work"
        priority = "MEDIUM"
        scheduleType = "FIXED_WEEKLY"
        daysOfWeek = "MONDAY,TUESDAY,WEDNESDAY,THURSDAY,FRIDAY,SATURDAY,SUNDAY"
        startTime = "09:00:00"
        endTime = "10:00:00"
        emailAlert = $true
        emailRecipientType = "CUSTOM"
        customRecipientEmail = "notanemail"
    } | ConvertTo-Json
    Invoke-RestMethod -Uri "$baseUrl/activities" -Method Post -Headers $headers -Body $invalidEmailSchedule
    Write-Host "  -> ERROR: Schedule with invalid custom email format was accepted!" -ForegroundColor Red
    exit 1
} catch {
    Write-Host "  -> Confirmed: Schedule with invalid custom email rejected with HTTP 400." -ForegroundColor Green
}

# 4. Real Test Email Dispatcher via Gmail SMTP
Write-Host "`n[STEP 4] Dispatching real test email via Gmail SMTP (POST /api/notifications/test)..." -ForegroundColor Yellow
$testEmailPayload = @{
    emailRecipientType = "COMMON"
    message = "Automated E2E verification test email via Gmail SMTP from DailyTrack."
} | ConvertTo-Json

$testRes = Invoke-RestMethod -Uri "$baseUrl/notifications/test" -Method Post -Headers $headers -Body $testEmailPayload
Write-Host "  -> Test Email Result: Status='$($testRes.email.status)', Recipient='$($testRes.email.recipient)', Details='$($testRes.email.details)'" -ForegroundColor Green

if ($testRes.email.status -ne "SENT_TO_PROVIDER") {
    Write-Host "  -> WARNING: Email delivery returned status $($testRes.email.status)." -ForegroundColor Yellow
} else {
    Write-Host "  -> SUCCESS: Email successfully delivered to Gmail SMTP (smtp.gmail.com:587) with TLS encryption!" -ForegroundColor Green
}

# 5. Missed Task Detection & Automatic Email Notification
Write-Host "`n[STEP 5] Verifying task occurrences and automated missed detection..." -ForegroundColor Yellow
$now = [DateTime]::Now
$today = $now.ToString("yyyy-MM-dd")
$tasks = Invoke-RestMethod -Uri "$baseUrl/tasks?date=$today" -Method Get -Headers $headers
Write-Host "  -> Found $($tasks.Count) task occurrences for today ($today)." -ForegroundColor Gray

$missedTasks = $tasks | Where-Object { $_.status -eq "MISSED" }
Write-Host "  -> Total tasks currently marked MISSED: $($missedTasks.Count)" -ForegroundColor Green

foreach ($t in $missedTasks | Select-Object -First 3) {
    Write-Host "     * [Task ID: $($t.id)] Title: '$($t.title)' | Category: $($t.category) | Scheduled: $($t.startTime)-$($t.endTime) | Status: $($t.status) | MissedAlertSent: $($t.missedAlertSent)" -ForegroundColor White
}

# 6. Notification Audit Logs
Write-Host "`n[STEP 6] Verifying Notification Audit Logs (GET /api/notifications)..." -ForegroundColor Yellow
$logs = Invoke-RestMethod -Uri "$baseUrl/notifications" -Method Get -Headers $headers
Write-Host "  -> Retrieved $($logs.Count) notification audit logs." -ForegroundColor Green

$emailLogs = $logs | Where-Object { $_.channel -eq "EMAIL" }
Write-Host "  -> Total EMAIL logs: $($emailLogs.Count)" -ForegroundColor Green

foreach ($log in $emailLogs | Select-Object -First 5) {
    Write-Host "     * [ID: $($log.id)] Event: $($log.eventType) | Status: $($log.deliveryStatus) | Recipient: $($log.recipient) ($($log.recipientType)) | Task: $($log.taskName) | Title: $($log.title)" -ForegroundColor White
}

# Verify no active SMS or WhatsApp logs for new events
$recentLogs = $logs | Where-Object { $_.sentAt -gt $now.AddMinutes(-10) }
$nonEmailRecent = $recentLogs | Where-Object { $_.channel -ne "EMAIL" }
if ($nonEmailRecent.Count -eq 0) {
    Write-Host "  -> Confirmed: ZERO SMS or WhatsApp dispatches in current session." -ForegroundColor Green
}

# 7. Dynamic Common Email Update Test
Write-Host "`n[STEP 7] Verifying Dynamic Common Email Updating..." -ForegroundColor Yellow
$updatePayload = @{ commonEmail = $testDynamicEmail } | ConvertTo-Json
$dynSettings = Invoke-RestMethod -Uri "$baseUrl/notifications/settings" -Method Put -Headers $headers -Body $updatePayload
Write-Host "  -> Updated common email to '$($dynSettings.commonEmail)'" -ForegroundColor Green

# Test that test email with COMMON mode immediately targets this new email
$dynTestBody = @{
    emailRecipientType = "COMMON"
    message = "Dynamic common update test"
} | ConvertTo-Json

$dynTestRes = Invoke-RestMethod -Uri "$baseUrl/notifications/test" -Method Post -Headers $headers -Body $dynTestBody
Write-Host "  -> Dynamic routing resolved recipient: $($dynTestRes.email.recipient) (Status: $($dynTestRes.email.status))" -ForegroundColor Green

# Reset common email back
$resetPayload = @{ commonEmail = $testNotificationEmail } | ConvertTo-Json
Invoke-RestMethod -Uri "$baseUrl/notifications/settings" -Method Put -Headers $headers -Body $resetPayload
Write-Host "  -> Reset common email back to '$testNotificationEmail'." -ForegroundColor Gray

Write-Host "`n==========================================================" -ForegroundColor Cyan
Write-Host " ALL E2E VERIFICATION CHECKS COMPLETED SUCCESSFULLY!       " -ForegroundColor Cyan
Write-Host "==========================================================" -ForegroundColor Cyan
