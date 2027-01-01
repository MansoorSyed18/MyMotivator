package com.lifegrid.service;

import com.lifegrid.model.Activity;
import com.lifegrid.model.NotificationLog;
import com.lifegrid.model.TaskOccurrence;
import com.lifegrid.model.User;
import com.lifegrid.model.enums.NotificationChannel;
import com.lifegrid.model.enums.NotificationEventType;
import com.lifegrid.model.enums.Priority;
import com.lifegrid.model.enums.ScheduleType;
import com.lifegrid.model.enums.TaskStatus;
import com.lifegrid.repository.ActivityRepository;
import com.lifegrid.repository.NotificationLogRepository;
import com.lifegrid.repository.TaskOccurrenceRepository;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Proxy;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Automated reliability tests verifying browser-independent, restart-safe,
 * idempotent missed-task email scheduling using mocked JavaMailSender (no real emails sent).
 */
class NotificationSchedulerReliabilityTest {

    private static final ZoneId KOLKATA = ZoneId.of("Asia/Kolkata");

    private final List<Activity> activities = new ArrayList<>();
    private final List<TaskOccurrence> occurrences = new ArrayList<>();
    private final List<NotificationLog> notificationLogs = new ArrayList<>();
    private final AtomicLong nextOccurrenceId = new AtomicLong(1);
    private final AtomicLong nextLogId = new AtomicLong(1);
    private final AtomicInteger sentEmailCount = new AtomicInteger(0);
    private final AtomicReference<RuntimeException> smtpFailureRef = new AtomicReference<>(null);
    private final AtomicReference<Instant> clockInstant = new AtomicReference<>(
            ZonedDateTime.of(2027, 1, 2, 11, 0, 0, 0, KOLKATA).toInstant()
    );

    private NotificationService notificationService;
    private TaskTrackingService taskTrackingService;
    private ScheduledTaskChecker scheduledTaskChecker;

    private User testUser;
    private Activity dailyWorkout;

    @BeforeEach
    void setUp() {
        activities.clear();
        occurrences.clear();
        notificationLogs.clear();
        nextOccurrenceId.set(1);
        nextLogId.set(1);
        sentEmailCount.set(0);
        smtpFailureRef.set(null);
        SecurityContextHolder.clearContext();

        clockInstant.set(ZonedDateTime.of(2027, 1, 2, 11, 0, 0, 0, KOLKATA).toInstant());
        Clock mutableClock = new Clock() {
            @Override
            public ZoneId getZone() {
                return KOLKATA;
            }

            @Override
            public Clock withZone(ZoneId zone) {
                return this;
            }

            @Override
            public Instant instant() {
                return clockInstant.get();
            }
        };

        TaskOccurrenceRepository taskRepo = (TaskOccurrenceRepository) Proxy.newProxyInstance(
                TaskOccurrenceRepository.class.getClassLoader(),
                new Class<?>[]{TaskOccurrenceRepository.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "save" -> {
                        TaskOccurrence task = (TaskOccurrence) args[0];
                        if (task.getId() == null) {
                            task.setId(nextOccurrenceId.getAndIncrement());
                            occurrences.add(task);
                        } else if (!occurrences.contains(task)) {
                            occurrences.add(task);
                        }
                        yield task;
                    }
                    case "existsByUserAndActivityAndOccurrenceDate" -> {
                        User u = (User) args[0];
                        Activity a = (Activity) args[1];
                        LocalDate d = (LocalDate) args[2];
                        yield occurrences.stream().anyMatch(t ->
                                t.getUser().getId().equals(u.getId())
                                        && t.getActivity().getId().equals(a.getId())
                                        && t.getOccurrenceDate().equals(d));
                    }
                    case "findPendingTasksForDateOrEarlier" -> {
                        LocalDate date = (LocalDate) args[0];
                        TaskStatus status = (TaskStatus) args[1];
                        yield occurrences.stream()
                                .filter(t -> !t.getOccurrenceDate().isAfter(date) && t.getStatus() == status)
                                .toList();
                    }
                    case "findPendingTasksNeedingReminder" -> {
                        LocalDate date = (LocalDate) args[0];
                        TaskStatus status = (TaskStatus) args[1];
                        yield occurrences.stream()
                                .filter(t -> t.getOccurrenceDate().equals(date)
                                        && t.getStatus() == status
                                        && !t.isReminderAlertSent())
                                .toList();
                    }
                    case "findMissedTasksPendingEmail" -> {
                        LocalDate minDate = (LocalDate) args[0];
                        LocalDate maxDate = (LocalDate) args[1];
                        TaskStatus status = (TaskStatus) args[2];
                        yield occurrences.stream()
                                .filter(t -> !t.getOccurrenceDate().isBefore(minDate)
                                        && !t.getOccurrenceDate().isAfter(maxDate)
                                        && t.getStatus() == status
                                        && !t.isMissedEmailSent())
                                .toList();
                    }
                    case "findByUserAndOccurrenceDateBetweenOrderByOccurrenceDateAscScheduledStartTimeAsc" -> {
                        User u = (User) args[0];
                        LocalDate start = (LocalDate) args[1];
                        LocalDate end = (LocalDate) args[2];
                        yield occurrences.stream()
                                .filter(t -> t.getUser().getId().equals(u.getId())
                                        && !t.getOccurrenceDate().isBefore(start)
                                        && !t.getOccurrenceDate().isAfter(end))
                                .toList();
                    }
                    default -> null;
                }
        );

        ActivityRepository actRepo = (ActivityRepository) Proxy.newProxyInstance(
                ActivityRepository.class.getClassLoader(),
                new Class<?>[]{ActivityRepository.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "findByActiveTrue" -> activities.stream().filter(Activity::isActive).toList();
                    case "findByUserAndActiveTrue" -> {
                        User u = (User) args[0];
                        yield activities.stream()
                                .filter(a -> a.isActive() && a.getUser().getId().equals(u.getId()))
                                .toList();
                    }
                    default -> List.of();
                }
        );

        NotificationLogRepository logRepo = (NotificationLogRepository) Proxy.newProxyInstance(
                NotificationLogRepository.class.getClassLoader(),
                new Class<?>[]{NotificationLogRepository.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "save" -> {
                        NotificationLog entry = (NotificationLog) args[0];
                        if (entry.getId() == null) {
                            entry.setId(nextLogId.getAndIncrement());
                        }
                        if (entry.getSentAt() == null) {
                            entry.setSentAt(LocalDateTime.now(mutableClock));
                        }
                        notificationLogs.add(entry);
                        yield entry;
                    }
                    case "countByTaskOccurrenceAndEventTypeAndChannelAndStatus" -> {
                        TaskOccurrence task = (TaskOccurrence) args[0];
                        NotificationEventType eventType = (NotificationEventType) args[1];
                        NotificationChannel channel = (NotificationChannel) args[2];
                        String status = (String) args[3];
                        yield notificationLogs.stream()
                                .filter(l -> l.getTaskOccurrence() != null
                                        && l.getTaskOccurrence().getId().equals(task.getId())
                                        && l.getEventType() == eventType
                                        && l.getChannel() == channel
                                        && status.equals(l.getStatus()))
                                .count();
                    }
                    case "findTopByTaskOccurrenceAndEventTypeAndChannelOrderBySentAtDesc" -> {
                        TaskOccurrence task = (TaskOccurrence) args[0];
                        NotificationEventType eventType = (NotificationEventType) args[1];
                        NotificationChannel channel = (NotificationChannel) args[2];
                        yield notificationLogs.stream()
                                .filter(l -> l.getTaskOccurrence() != null
                                        && l.getTaskOccurrence().getId().equals(task.getId())
                                        && l.getEventType() == eventType
                                        && l.getChannel() == channel)
                                .max(Comparator.comparing(NotificationLog::getSentAt)
                                        .thenComparing(NotificationLog::getId));
                    }
                    default -> Optional.empty();
                }
        );

        JavaMailSender mailSender = (JavaMailSender) Proxy.newProxyInstance(
                JavaMailSender.class.getClassLoader(),
                new Class<?>[]{JavaMailSender.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "createMimeMessage" -> new MimeMessage(Session.getInstance(new Properties()));
                    case "send" -> {
                        RuntimeException ex = smtpFailureRef.get();
                        if (ex != null) {
                            throw ex;
                        }
                        sentEmailCount.incrementAndGet();
                        yield null;
                    }
                    default -> null;
                }
        );

        notificationService = new NotificationService(logRepo, taskRepo, new NotificationTemplateEngine(), mailSender);
        notificationService.setClock(mutableClock);
        ReflectionTestUtils.setField(notificationService, "emailNotificationsEnabled", true);
        ReflectionTestUtils.setField(notificationService, "mailUsername", "sender@example.com");
        ReflectionTestUtils.setField(notificationService, "mailPassword", "dummy-app-password-for-tests");
        ReflectionTestUtils.setField(notificationService, "frontendUrl", "https://mymotivator-frontend-ten.vercel.app");

        taskTrackingService = new TaskTrackingService(taskRepo, actRepo, notificationService);
        scheduledTaskChecker = new ScheduledTaskChecker(taskTrackingService);

        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("alex");
        testUser.setEmail("alex@example.com");
        testUser.setNotificationEmail("alex.alerts@example.com");

        dailyWorkout = Activity.builder()
                .id(100L)
                .user(testUser)
                .title("Morning Workout")
                .category("Health")
                .priority(Priority.HIGH)
                .scheduleType(ScheduleType.FIXED_WEEKLY)
                .daysOfWeek("MONDAY,TUESDAY,WEDNESDAY,THURSDAY,FRIDAY,SATURDAY,SUNDAY")
                .startTime(LocalTime.of(8, 0))
                .endTime(LocalTime.of(9, 0))
                .emailAlert(true)
                .notifyOnMissed(true)
                .active(true)
                .build();
        dailyWorkout.setCreatedAt(LocalDateTime.of(2026, 12, 30, 6, 0));
        activities.add(dailyWorkout);
    }

    private TaskOccurrence createOccurrence(LocalDate date, LocalTime start, LocalTime end, TaskStatus status) {
        TaskOccurrence t = TaskOccurrence.builder()
                .id(nextOccurrenceId.getAndIncrement())
                .user(testUser)
                .activity(dailyWorkout)
                .occurrenceDate(date)
                .scheduledStartTime(start)
                .scheduledEndTime(end)
                .status(status)
                .build();
        occurrences.add(t);
        return t;
    }

    private ZonedDateTime atKolkata(int year, int month, int day, int hour, int minute) {
        ZonedDateTime zdt = ZonedDateTime.of(year, month, day, hour, minute, 0, 0, KOLKATA);
        clockInstant.set(zdt.toInstant());
        return zdt;
    }

    @Test
    void scenarios1To4_browserOpenClosedLoggedOutOrMobileOff_backendSendsMissedEmailIndependently() {
        // No HTTP request, no browser timer, no SecurityContextHolder authentication (logged out / browser closed / mobile off)
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        dailyWorkout.setCreatedAt(LocalDateTime.of(2027, 1, 2, 6, 0));

        TaskOccurrence overdueTask = createOccurrence(
                LocalDate.of(2027, 1, 2), LocalTime.of(8, 0), LocalTime.of(9, 0), TaskStatus.PENDING);

        taskTrackingService.checkAndMarkMissedTasksAt(atKolkata(2027, 1, 2, 9, 15));

        assertEquals(TaskStatus.MISSED, overdueTask.getStatus());
        assertTrue(overdueTask.isMissedEmailSent());
        assertEquals(1, sentEmailCount.get());
        assertEquals(1, notificationLogs.size());
        assertEquals("SENT_TO_PROVIDER", notificationLogs.get(0).getStatus());
    }

    @Test
    void scenario5And6_backendDowntimeAndRestartRecovery_processesMissedDaysAndLeavesCompletedUntouched() {
        // Historical completed task from Dec 31 must never be altered
        TaskOccurrence completedDec31 = createOccurrence(
                LocalDate.of(2026, 12, 31), LocalTime.of(8, 0), LocalTime.of(9, 0), TaskStatus.COMPLETED);
        // Existing pending task missed while backend was down on Jan 1
        TaskOccurrence pendingJan1 = createOccurrence(
                LocalDate.of(2027, 1, 1), LocalTime.of(8, 0), LocalTime.of(9, 0), TaskStatus.PENDING);

        // Backend was stopped on Jan 1 — zero emails sent during downtime
        assertEquals(0, sentEmailCount.get());

        // Backend restarts on Jan 2 at 10:30 AM (Asia/Kolkata): recovery runs immediately
        taskTrackingService.checkAndMarkMissedTasksAt(atKolkata(2027, 1, 2, 10, 30));

        assertEquals(TaskStatus.COMPLETED, completedDec31.getStatus());
        assertFalse(completedDec31.isMissedEmailSent());
        assertEquals(TaskStatus.MISSED, pendingJan1.getStatus());
        assertTrue(pendingJan1.isMissedEmailSent());

        // Also verifies Dec 30 (createdAt day), Jan 1, and Jan 2 occurrences were evaluated
        assertTrue(sentEmailCount.get() >= 2, "Missed tasks from downtime and today should be processed on restart");
    }

    @Test
    void scenario6b_startupRecoveryEventListenerTriggersCheckWithoutWaitingForScheduledTick() {
        // Confirm ScheduledTaskChecker.runStartupRecovery runs cleanly with no HTTP/user session
        scheduledTaskChecker.runStartupRecovery();
        // Verify activity created prior to today is recovered cleanly
        assertFalse(occurrences.isEmpty());
    }

    @Test
    void scenario7_missingSmtpCredentials_logsClearErrorAndRecoversOnceConfigured() {
        ReflectionTestUtils.setField(notificationService, "mailUsername", "");
        ReflectionTestUtils.setField(notificationService, "mailPassword", "");
        dailyWorkout.setCreatedAt(LocalDateTime.of(2027, 1, 2, 6, 0));

        TaskOccurrence overdueTask = createOccurrence(
                LocalDate.of(2027, 1, 2), LocalTime.of(8, 0), LocalTime.of(9, 0), TaskStatus.PENDING);

        // First scan with missing creds
        taskTrackingService.checkAndMarkMissedTasksAt(atKolkata(2027, 1, 2, 9, 5));

        assertEquals(TaskStatus.MISSED, overdueTask.getStatus());
        assertFalse(overdueTask.isMissedEmailSent(), "Must remain eligible for recovery once credentials are added");
        assertEquals(0, sentEmailCount.get());
        long notConfiguredCount = notificationLogs.stream()
                .filter(l -> l.getTaskOccurrence().getId().equals(overdueTask.getId()) && "NOT_CONFIGURED".equals(l.getStatus()))
                .count();
        assertEquals(1, notConfiguredCount);
        assertTrue(notificationLogs.stream().anyMatch(l -> l.getFailureReason().contains("MAIL_USERNAME")));

        // Second scan 1 minute later while still missing creds must NOT spam duplicate NOT_CONFIGURED logs
        taskTrackingService.checkAndMarkMissedTasksAt(atKolkata(2027, 1, 2, 9, 6));
        notConfiguredCount = notificationLogs.stream()
                .filter(l -> l.getTaskOccurrence().getId().equals(overdueTask.getId()) && "NOT_CONFIGURED".equals(l.getStatus()))
                .count();
        assertEquals(1, notConfiguredCount, "Should throttle repeated NOT_CONFIGURED logs");

        // Now user configures Gmail credentials and restarts backend -> immediate recovery sends the missed email!
        ReflectionTestUtils.setField(notificationService, "mailUsername", "sender@example.com");
        ReflectionTestUtils.setField(notificationService, "mailPassword", "new-app-password");

        taskTrackingService.checkAndMarkMissedTasksAt(atKolkata(2027, 1, 2, 9, 7));

        assertTrue(overdueTask.isMissedEmailSent());
        assertTrue(sentEmailCount.get() >= 1);
    }

    @Test
    void scenario8_temporarySmtpFailure_retriesSafelyWithCooldownAndCapsMaxAttempts() {
        smtpFailureRef.set(new MailSendException("Temporary SMTP connection reset"));

        TaskOccurrence overdueTask = createOccurrence(
                LocalDate.of(2027, 1, 2), LocalTime.of(8, 0), LocalTime.of(9, 0), TaskStatus.PENDING);
        // Disable auto-generation of older days in this test to keep counts exact for overdueTask
        dailyWorkout.setCreatedAt(LocalDateTime.of(2027, 1, 2, 6, 0));

        // Attempt 1 at 09:05 -> fails
        taskTrackingService.checkAndMarkMissedTasksAt(atKolkata(2027, 1, 2, 9, 5));
        assertEquals(TaskStatus.MISSED, overdueTask.getStatus());
        assertFalse(overdueTask.isMissedEmailSent());
        assertEquals(1, notificationLogs.size());
        assertEquals("FAILED", notificationLogs.get(0).getStatus());

        // Scan at 09:07 (inside 5-min cooldown) -> skipped!
        taskTrackingService.checkAndMarkMissedTasksAt(atKolkata(2027, 1, 2, 9, 7));
        assertEquals(1, notificationLogs.size(), "Cooldown must prevent rapid retry spam");

        // SMTP recovers before Attempt 2 at 09:11 (after 5-min cooldown) -> succeeds!
        smtpFailureRef.set(null);
        taskTrackingService.checkAndMarkMissedTasksAt(atKolkata(2027, 1, 2, 9, 11));
        assertTrue(overdueTask.isMissedEmailSent());
        assertEquals(1, sentEmailCount.get());
        assertEquals("SENT_TO_PROVIDER", notificationLogs.get(notificationLogs.size() - 1).getStatus());

        // Verify max retry cap stops endless retries when SMTP stays down
        smtpFailureRef.set(new MailSendException("Persistent SMTP outage"));
        TaskOccurrence failingTask = createOccurrence(
                LocalDate.of(2027, 1, 2), LocalTime.of(9, 0), LocalTime.of(9, 15), TaskStatus.PENDING);

        taskTrackingService.checkAndMarkMissedTasksAt(atKolkata(2027, 1, 2, 9, 20)); // attempt 1
        taskTrackingService.checkAndMarkMissedTasksAt(atKolkata(2027, 1, 2, 9, 26)); // attempt 2
        taskTrackingService.checkAndMarkMissedTasksAt(atKolkata(2027, 1, 2, 9, 32)); // attempt 3
        taskTrackingService.checkAndMarkMissedTasksAt(atKolkata(2027, 1, 2, 9, 45)); // capped

        long failedForTask = notificationLogs.stream()
                .filter(l -> l.getTaskOccurrence().getId().equals(failingTask.getId()) && "FAILED".equals(l.getStatus()))
                .count();
        assertEquals(NotificationService.MAX_RETRY_ATTEMPTS, failedForTask, "Retries must stop at MAX_RETRY_ATTEMPTS");
    }

    @Test
    void scenario9_emailAlreadySent_neverSendsDuplicateEmail() {
        dailyWorkout.setCreatedAt(LocalDateTime.of(2027, 1, 2, 6, 0));
        TaskOccurrence overdueTask = createOccurrence(
                LocalDate.of(2027, 1, 2), LocalTime.of(8, 0), LocalTime.of(9, 0), TaskStatus.PENDING);

        taskTrackingService.checkAndMarkMissedTasksAt(atKolkata(2027, 1, 2, 9, 10));
        assertEquals(1, sentEmailCount.get());

        // Run scheduler multiple more times -> still only 1 email sent
        taskTrackingService.checkAndMarkMissedTasksAt(atKolkata(2027, 1, 2, 9, 11));
        taskTrackingService.checkAndMarkMissedTasksAt(atKolkata(2027, 1, 2, 9, 30));
        assertEquals(1, sentEmailCount.get(), "Duplicate email must never be sent");

        // Even if flag were out of sync in memory, NotificationLog guard prevents duplicate send
        overdueTask.setMissedEmailSent(false);
        notificationService.sendTaskNotification(overdueTask, NotificationEventType.TASK_MISSED);
        assertEquals(1, sentEmailCount.get(), "Log-based idempotency must block duplicate email");
        assertTrue(overdueTask.isMissedEmailSent());
    }

    @Test
    void scenario10_futureActivity_isNeverMarkedMissedAndNeverSendsEmail() {
        dailyWorkout.setCreatedAt(LocalDateTime.of(2027, 1, 2, 6, 0));
        TaskOccurrence laterToday = createOccurrence(
                LocalDate.of(2027, 1, 2), LocalTime.of(14, 0), LocalTime.of(15, 0), TaskStatus.PENDING);
        TaskOccurrence tomorrow = createOccurrence(
                LocalDate.of(2027, 1, 3), LocalTime.of(8, 0), LocalTime.of(9, 0), TaskStatus.PENDING);

        taskTrackingService.checkAndMarkMissedTasksAt(atKolkata(2027, 1, 2, 10, 0));

        assertEquals(TaskStatus.PENDING, laterToday.getStatus());
        assertEquals(TaskStatus.PENDING, tomorrow.getStatus());
        assertFalse(laterToday.isMissedEmailSent());
        assertFalse(tomorrow.isMissedEmailSent());
        assertEquals(0, sentEmailCount.get());
    }
}
