package com.lifegrid.service;

import com.lifegrid.dto.TestNotificationRequest;
import com.lifegrid.dto.TestNotificationResponse;
import com.lifegrid.model.Activity;
import com.lifegrid.model.NotificationLog;
import com.lifegrid.model.TaskOccurrence;
import com.lifegrid.model.User;
import com.lifegrid.model.enums.NotificationChannel;
import com.lifegrid.model.enums.NotificationEventType;
import com.lifegrid.model.enums.TaskStatus;
import com.lifegrid.repository.NotificationLogRepository;
import com.lifegrid.repository.TaskOccurrenceRepository;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private static final ZoneId KOLKATA_ZONE = ZoneId.of("Asia/Kolkata");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public static final int MAX_RETRY_ATTEMPTS = 3;
    public static final int RETRY_COOLDOWN_MINUTES = 5;
    public static final int NOT_CONFIGURED_LOG_COOLDOWN_MINUTES = 60;

    private final NotificationLogRepository notificationLogRepository;
    private final TaskOccurrenceRepository taskOccurrenceRepository;
    private final NotificationTemplateEngine templateEngine;
    private final JavaMailSender mailSender;
    private Clock clock = Clock.system(KOLKATA_ZONE);

    @Value("${app.notifications.email.enabled:true}")
    private boolean emailNotificationsEnabled;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Value("${spring.mail.password:}")
    private String mailPassword;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    public NotificationService(NotificationLogRepository notificationLogRepository,
                               TaskOccurrenceRepository taskOccurrenceRepository,
                               NotificationTemplateEngine templateEngine,
                               JavaMailSender mailSender) {
        this.notificationLogRepository = notificationLogRepository;
        this.taskOccurrenceRepository = taskOccurrenceRepository;
        this.templateEngine = templateEngine;
        this.mailSender = mailSender;
    }

    public boolean isEmailNotificationsEnabled() {
        return emailNotificationsEnabled;
    }

    public boolean areMailCredentialsConfigured() {
        return emailNotificationsEnabled
                && mailUsername != null && !mailUsername.isBlank()
                && mailPassword != null && !mailPassword.isBlank();
    }

    void setClock(Clock clock) {
        this.clock = clock;
    }

    /**
     * Fully automatic task-event notification dispatcher.
     * Evaluates schedule preferences, channel-level idempotency flags, bounded retry/cooldown,
     * custom templates, resolves common or custom email recipients, and dispatches dynamic
     * emails via Gmail SMTP without blocking database connections with Thread.sleep.
     */
    @Transactional
    public void sendTaskNotification(TaskOccurrence task, NotificationEventType eventType) {
        if (task == null || task.getActivity() == null || task.getUser() == null) {
            return;
        }

        Activity activity = task.getActivity();
        User user = task.getUser();

        // 1. Check if email notifications are enabled for this schedule
        if (!activity.isEmailAlert()) {
            log.debug("[NOTIFICATION] Skipped: email alerts disabled for activity '{}' (ID: {}).",
                    activity.getTitle(), activity.getId());
            return;
        }

        // 2. Verify event trigger preference on the schedule
        boolean eventEnabled = switch (eventType) {
            case UPCOMING_REMINDER -> activity.isNotifyOnUpcoming();
            case TASK_MISSED -> activity.isNotifyOnMissed();
            case TASK_COMPLETED -> activity.isNotifyOnCompletion();
            case LATE_COMPLETED -> activity.isNotifyOnLateCompletion();
            case TEST -> true;
        };

        if (!eventEnabled) {
            log.info("[NOTIFICATION] Skipped: event {} is disabled for activity '{}' (ID: {}).",
                    eventType, activity.getTitle(), activity.getId());
            return;
        }

        // 3. Strict Idempotency Check: Prevent duplicate emails for the same task occurrence
        if (task.isChannelAlertSent(eventType, NotificationChannel.EMAIL)) {
            log.info("[NOTIFICATION] Skipped (already sent): event {} email for Task ID {} ('{}') was already processed.",
                    eventType, task.getId(), activity.getTitle());
            return;
        }

        // 3b. Check NotificationLog history for duplicate protection, retry cap, and cooldown
        Optional<NotificationLog> latestLogOpt = notificationLogRepository
                .findTopByTaskOccurrenceAndEventTypeAndChannelOrderBySentAtDesc(task, eventType, NotificationChannel.EMAIL);
        long failedAttempts = notificationLogRepository
                .countByTaskOccurrenceAndEventTypeAndChannelAndStatus(task, eventType, NotificationChannel.EMAIL, "FAILED");
        LocalDateTime now = LocalDateTime.now(clock);

        if (latestLogOpt.isPresent()) {
            NotificationLog latestLog = latestLogOpt.get();
            if ("SENT_TO_PROVIDER".equals(latestLog.getStatus()) || "DELIVERED".equals(latestLog.getStatus())) {
                log.info("[NOTIFICATION] Skipped (already sent in log): Task ID {} ('{}', Event: {}). Syncing idempotency flag.",
                        task.getId(), activity.getTitle(), eventType);
                task.markChannelAlertSent(eventType, NotificationChannel.EMAIL);
                if (eventType == NotificationEventType.TASK_MISSED) {
                    task.setMissedAlertSent(true);
                }
                taskOccurrenceRepository.save(task);
                return;
            }
        }

        if (failedAttempts >= MAX_RETRY_ATTEMPTS) {
            log.warn("[NOTIFICATION] Skipped: retry limit reached ({}/{}) for Task ID {} ('{}', Event: {}).",
                    failedAttempts, MAX_RETRY_ATTEMPTS, task.getId(), activity.getTitle(), eventType);
            return;
        }

        boolean credsReady = areMailCredentialsConfigured();
        if (!credsReady) {
            if (latestLogOpt.isPresent()
                    && "NOT_CONFIGURED".equals(latestLogOpt.get().getStatus())
                    && latestLogOpt.get().getSentAt() != null
                    && latestLogOpt.get().getSentAt().plusMinutes(NOT_CONFIGURED_LOG_COOLDOWN_MINUTES).isAfter(now)) {
                log.debug("[NOTIFICATION] Skipped repeated NOT_CONFIGURED log for Task ID {} ('{}', Event: {}).",
                        task.getId(), activity.getTitle(), eventType);
                return;
            }
        } else if (latestLogOpt.isPresent() && "FAILED".equals(latestLogOpt.get().getStatus())) {
            NotificationLog latestLog = latestLogOpt.get();
            if (latestLog.getSentAt() != null && latestLog.getSentAt().plusMinutes(RETRY_COOLDOWN_MINUTES).isAfter(now)) {
                log.info("[NOTIFICATION] Skipped (retry cooldown active): Task ID {} ('{}', Event: {}) failed at {}; next attempt after {} min.",
                        task.getId(), activity.getTitle(), eventType, latestLog.getSentAt(), RETRY_COOLDOWN_MINUTES);
                return;
            }
            log.info("[NOTIFICATION] Retry attempt {}/{} for Task ID {} ('{}', Event: {}).",
                    failedAttempts + 1, MAX_RETRY_ATTEMPTS, task.getId(), activity.getTitle(), eventType);
        } else if (latestLogOpt.isPresent() && "NOT_CONFIGURED".equals(latestLogOpt.get().getStatus())) {
            log.info("[NOTIFICATION] SMTP credentials now available — recovering previously unsent {} email for Task ID {} ('{}').",
                    eventType, task.getId(), activity.getTitle());
        }

        String taskName = activity.getTitle();
        String customTemplate = switch (eventType) {
            case UPCOMING_REMINDER -> activity.getCustomUpcomingTemplate();
            case TASK_MISSED -> activity.getCustomMissedTemplate();
            case TASK_COMPLETED -> activity.getCustomCompletedTemplate();
            case LATE_COMPLETED -> activity.getCustomLateTemplate();
            case TEST -> null;
        };

        // 4. Resolve Recipient Email: COMMON vs CUSTOM
        String recipientMode = (activity.getEmailRecipientType() != null && !activity.getEmailRecipientType().isBlank())
                ? activity.getEmailRecipientType().trim().toUpperCase()
                : "COMMON";

        String targetEmail;
        String failureReason = null;

        if ("CUSTOM".equals(recipientMode)) {
            targetEmail = activity.getCustomRecipientEmail();
            if (targetEmail == null || targetEmail.isBlank()) {
                failureReason = "Schedule is configured for Custom email recipient, but no custom email address was provided.";
            } else {
                targetEmail = targetEmail.trim().toLowerCase();
                if (!isValidEmail(targetEmail)) {
                    failureReason = "Custom recipient email address is invalid: " + maskContact(activity.getCustomRecipientEmail());
                }
            }
        } else {
            // COMMON: dynamically tracks latest user common notification email
            targetEmail = user.getEffectiveNotificationEmail();
            if (targetEmail == null || targetEmail.isBlank()) {
                failureReason = "User has no common notification email configured in account settings.";
            } else {
                targetEmail = targetEmail.trim().toLowerCase();
                if (!isValidEmail(targetEmail)) {
                    failureReason = "User common notification email address is invalid: " + maskContact(targetEmail);
                }
            }
        }

        // 5. Handle recipient validation failures: Record clear failure and DO NOT silently send elsewhere
        if (failureReason != null) {
            log.warn("[NOTIFICATION] Email dispatch aborted for task '{}' (ID: {}): {}", taskName, task.getId(), failureReason);
            logNotification(user, task, taskName, eventType, NotificationChannel.EMAIL,
                    targetEmail != null ? targetEmail : "NOT_SET",
                    "LifeGrid: " + taskName,
                    failureReason,
                    "FAILED",
                    failureReason,
                    null,
                    recipientMode);
            // Mark alert sent so scheduler doesn't repeatedly retry invalid/missing recipient configuration
            task.markChannelAlertSent(eventType, NotificationChannel.EMAIL);
            if (eventType == NotificationEventType.TASK_MISSED) {
                task.setMissedAlertSent(true);
            }
            taskOccurrenceRepository.save(task);
            return;
        }

        // 6. Query weekly progress context from database (non-blocking)
        WeeklyProgressSnapshot progress = getWeeklyProgressSnapshot(user);

        // 7. Generate Dynamic Email Content
        String subject = templateEngine.resolveSubject(task, eventType);
        String plainTextBody = templateEngine.buildPlainTextEmail(
                task,
                eventType,
                customTemplate,
                user.getUsername(),
                frontendUrl,
                progress.completedThisWeek(),
                progress.missedThisWeek(),
                progress.weeklyRate()
        );
        String htmlBody = templateEngine.buildHtmlEmail(
                task,
                eventType,
                customTemplate,
                user.getUsername(),
                frontendUrl,
                progress.completedThisWeek(),
                progress.missedThisWeek(),
                progress.weeklyRate()
        );

        // 8. Dispatch Email via Gmail SMTP (single attempt per cycle; retries managed across cycles)
        log.info("[NOTIFICATION] Email sending started -> Task ID: {}, Activity: '{}', Event: {}, Recipient: {}, Attempt: {}/{}",
                task.getId(), taskName, eventType, maskContact(targetEmail), failedAttempts + 1, MAX_RETRY_ATTEMPTS);
        TestNotificationResponse.ChannelResult res = dispatchEmail(targetEmail, subject, plainTextBody, htmlBody);

        // 9. Record Notification Audit Log
        String logFailureReason = "NOT_CONFIGURED".equals(res.getStatus()) && res.getDetails() != null
                ? res.getDetails()
                : res.getError();
        logNotification(user, task, taskName, eventType, NotificationChannel.EMAIL, targetEmail, subject, plainTextBody,
                res.getStatus(), logFailureReason, res.getProviderMessageSid(), recipientMode);

        // 10. Update Idempotency flag ONLY on successful provider handoff (NOT on FAILED or NOT_CONFIGURED)
        if ("SENT_TO_PROVIDER".equals(res.getStatus()) || "DELIVERED".equals(res.getStatus())) {
            task.markChannelAlertSent(eventType, NotificationChannel.EMAIL);
            if (eventType == NotificationEventType.TASK_MISSED) {
                task.setMissedAlertSent(true);
            }
            taskOccurrenceRepository.save(task);
            log.info("[NOTIFICATION] Email successfully sent -> Task ID: {}, Event: {}, Recipient: {}",
                    task.getId(), eventType, maskContact(targetEmail));
        } else if ("NOT_CONFIGURED".equals(res.getStatus())) {
            log.warn("[NOTIFICATION] Email NOT sent (configuration missing) -> Task ID: {}, Event: {}. Kept eligible for recovery once SMTP credentials are set.",
                    task.getId(), eventType);
        } else {
            log.error("[NOTIFICATION] Email sending failed -> Task ID: {}, Event: {}, Attempt: {}/{}, Reason: {}",
                    task.getId(), eventType, failedAttempts + 1, MAX_RETRY_ATTEMPTS, sanitizeError(res.getError()));
        }
    }

    /**
     * Backward-compatible delegation for missed tasks.
     */
    @Transactional
    public void sendMissedActivityAlerts(TaskOccurrence task) {
        sendTaskNotification(task, NotificationEventType.TASK_MISSED);
    }

    /**
     * Developer test notification endpoint for testing Gmail SMTP connectivity.
     */
    @Transactional
    public TestNotificationResponse sendTestNotification(User user, TestNotificationRequest request) {
        String recipientMode = (request.getEmailRecipientType() != null && !request.getEmailRecipientType().isBlank())
                ? request.getEmailRecipientType().trim().toUpperCase()
                : "COMMON";

        String targetEmail;
        if ("CUSTOM".equals(recipientMode) && request.getCustomEmail() != null && !request.getCustomEmail().isBlank()) {
            targetEmail = request.getCustomEmail().trim().toLowerCase();
        } else if (request.getEmail() != null && !request.getEmail().isBlank()) {
            targetEmail = request.getEmail().trim().toLowerCase();
        } else {
            targetEmail = user.getEffectiveNotificationEmail();
        }

        log.info("DEVELOPMENT_TEST_NOTIFICATION requested by user '{}' for recipient '{}' (mode: {})",
                user.getUsername(), maskContact(targetEmail), recipientMode);

        TestNotificationResponse.ChannelResult emailResult;

        if (targetEmail == null || targetEmail.isBlank() || !isValidEmail(targetEmail)) {
            emailResult = new TestNotificationResponse.ChannelResult(
                    "FAILED",
                    targetEmail != null ? targetEmail : "none",
                    "Invalid or missing destination email address",
                    "INVALID_EMAIL_ADDRESS"
            );
        } else {
            String subject = "LifeGrid: Email Configuration Test";
            String customMsg = (request.getMessage() != null && !request.getMessage().isBlank())
                    ? request.getMessage().trim()
                    : "This is a direct test notification verifying Gmail SMTP delivery from LifeGrid.";

            String plainText = "Hey " + user.getUsername() + "!\n\n" + customMsg + "\n\n" +
                    "Your Gmail SMTP integration is working successfully.\n" +
                    "Sent at: " + LocalDateTime.now(KOLKATA_ZONE) + " (Asia/Kolkata)\n\n" +
                    "Regards,\nLifeGrid Assistant\n" + frontendUrl + "\n";

            String htmlBody = "<!DOCTYPE html><html><body style=\"font-family:sans-serif;background-color:#0f172a;color:#f8fafc;padding:32px;\">" +
                    "<div style=\"max-width:540px;margin:auto;background-color:#1e293b;padding:24px;border-radius:12px;border:1px solid #334155;\">" +
                    "<h2 style=\"color:#38bdf8;margin-top:0;\">LifeGrid Notification Test</h2>" +
                    "<p>Hey <strong>" + user.getUsername() + "</strong>,</p>" +
                    "<p>" + customMsg + "</p>" +
                    "<div style=\"background-color:#0f172a;padding:12px;border-radius:8px;border:1px solid #475569;font-size:12px;color:#94a3b8;\">" +
                    "SMTP Host: smtp.gmail.com:587 • TLS Active • Asia/Kolkata" +
                    "</div>" +
                    "<p style=\"margin-top:20px;\"><a href=\"" + frontendUrl + "/dashboard\" style=\"background-color:#0ea5e9;color:#fff;padding:10px 18px;border-radius:8px;text-decoration:none;font-size:13px;font-weight:bold;\">Open LifeGrid</a></p>" +
                    "</div></body></html>";

            emailResult = dispatchEmail(targetEmail, subject, plainText, htmlBody);

            logNotification(user, null, "Developer Test Notification", NotificationEventType.TEST,
                    NotificationChannel.EMAIL, targetEmail, subject, customMsg,
                    emailResult.getStatus(), emailResult.getError(), emailResult.getProviderMessageSid(), recipientMode);
        }

        return new TestNotificationResponse(LocalDateTime.now(KOLKATA_ZONE), emailResult);
    }

    /**
     * Dispatches multipart/alternative (Plain Text + HTML) email via Gmail SMTP.
     * Makes a single non-blocking attempt per call so DB transactions are not held open by Thread.sleep;
     * automatic retries for missed-task alerts are managed safely across scheduler cycles.
     */
    public TestNotificationResponse.ChannelResult dispatchEmail(String toEmail, String subject, String plainTextBody, String htmlBody) {
        if (!emailNotificationsEnabled) {
            log.warn("[SMTP] Email dispatch skipped: app.notifications.email.enabled is false.");
            return new TestNotificationResponse.ChannelResult(
                    "NOT_CONFIGURED",
                    toEmail,
                    "Email notifications disabled. Set EMAIL_NOTIFICATIONS_ENABLED=true in environment.",
                    "EMAIL_DISABLED"
            );
        }

        if (mailUsername == null || mailUsername.isBlank() || mailPassword == null || mailPassword.isBlank()) {
            log.warn("[SMTP] Email dispatch skipped: MAIL_USERNAME or MAIL_PASSWORD is not configured.");
            return new TestNotificationResponse.ChannelResult(
                    "NOT_CONFIGURED",
                    toEmail,
                    "SMTP credentials missing. Set MAIL_USERNAME and MAIL_PASSWORD (Gmail App Password) in environment.",
                    "SMTP_CREDENTIALS_MISSING"
            );
        }

        try {
            log.info("[SMTP] Dispatching email via Spring Mail to {}", maskContact(toEmail));

            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom(new InternetAddress(mailUsername, "LifeGrid Assistant"));
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(plainTextBody, htmlBody);

            mailSender.send(mimeMessage);

            log.info("[SMTP] Email successfully handed off to SMTP server for recipient: {}", maskContact(toEmail));
            return new TestNotificationResponse.ChannelResult(
                    "SENT_TO_PROVIDER",
                    toEmail,
                    "Email successfully handed off to SMTP provider (" + maskContact(mailUsername) + ")",
                    null
            );
        } catch (Exception e) {
            String cleanMsg = sanitizeError(e.getMessage());
            if (cleanMsg.contains("Authentication failed") || cleanMsg.contains("535")) {
                cleanMsg = cleanMsg + " (Verify Gmail 2-Step Verification is enabled and MAIL_PASSWORD is a valid 16-character App Password)";
            }
            log.error("[SMTP] Failed to send email to {}: {}", maskContact(toEmail), cleanMsg);
            return new TestNotificationResponse.ChannelResult(
                    "FAILED",
                    toEmail,
                    "SMTP transmission failed: " + cleanMsg,
                    cleanMsg
            );
        }
    }

    /**
     * Backward-compatible simple dispatch overload.
     */
    public TestNotificationResponse.ChannelResult dispatchEmail(String toEmail, String subject, String body) {
        return dispatchEmail(toEmail, subject, body, "<p>" + body.replace("\n", "<br/>") + "</p>");
    }

    @Transactional(readOnly = true)
    public List<NotificationLog> getUserNotificationLogs(User user) {
        return notificationLogRepository.findTop50ByUserOrderBySentAtDesc(user);
    }

    private void logNotification(User user, TaskOccurrence task, String taskName, NotificationEventType eventType,
                                 NotificationChannel channel, String recipient, String title, String message,
                                 String status, String failureReason, String providerMessageSid, String recipientType) {
        try {
            NotificationLog nLog = NotificationLog.builder()
                    .user(user)
                    .taskOccurrence(task)
                    .taskName(taskName)
                    .eventType(eventType)
                    .channel(channel)
                    .recipient(recipient)
                    .title(title)
                    .message(message)
                    .status(status)
                    .failureReason(failureReason)
                    .deliveryStatus(status)
                    .providerMessageSid(providerMessageSid)
                    .recipientType(recipientType)
                    .build();

            nLog.setSentAt(LocalDateTime.now(clock));
            notificationLogRepository.save(nLog);
        } catch (Exception e) {
            log.error("Failed to record notification log in database: {}", e.getMessage());
        }
    }

    private WeeklyProgressSnapshot getWeeklyProgressSnapshot(User user) {
        try {
            LocalDate today = LocalDate.now(KOLKATA_ZONE);
            LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            List<TaskOccurrence> weekTasks = taskOccurrenceRepository
                    .findByUserAndOccurrenceDateBetweenOrderByOccurrenceDateAscScheduledStartTimeAsc(user, weekStart, today);

            long completed = weekTasks.stream()
                    .filter(t -> t.getStatus() == TaskStatus.COMPLETED || t.getStatus() == TaskStatus.LATE_COMPLETED)
                    .count();
            long missed = weekTasks.stream()
                    .filter(t -> t.getStatus() == TaskStatus.MISSED)
                    .count();
            long total = weekTasks.size();

            double rate = total > 0 ? Math.round(((double) completed / total * 100.0) * 10.0) / 10.0 : 0.0;
            return new WeeklyProgressSnapshot(completed, missed, rate);
        } catch (Exception e) {
            log.debug("Could not fetch weekly snapshot for user {}: {}", user.getUsername(), e.getMessage());
            return new WeeklyProgressSnapshot(null, null, null);
        }
    }

    private record WeeklyProgressSnapshot(Long completedThisWeek, Long missedThisWeek, Double weeklyRate) {}

    private boolean isValidEmail(String email) {
        if (email == null || email.isBlank()) return false;
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    private String maskContact(String contact) {
        if (contact == null || contact.isBlank()) return "N/A";
        if (contact.contains("@")) {
            String[] parts = contact.split("@", 2);
            String name = parts[0];
            String domain = parts.length > 1 ? parts[1] : "";
            if (name.length() <= 2) {
                return name.charAt(0) + "***@" + domain;
            }
            return name.charAt(0) + "***" + name.charAt(name.length() - 1) + "@" + domain;
        }
        return "***";
    }

    private String sanitizeError(String error) {
        if (error == null) return "Unknown error";
        return error.replaceAll("(?i)(password|secret|key|token)[=:][^&\\s,;]+", "$1=***");
    }
}
