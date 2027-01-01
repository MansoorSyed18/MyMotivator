package com.lifegrid.service;

import com.lifegrid.dto.TaskOccurrenceDto;
import com.lifegrid.model.Activity;
import com.lifegrid.model.TaskOccurrence;
import com.lifegrid.model.User;
import com.lifegrid.model.enums.NotificationEventType;
import com.lifegrid.model.enums.ScheduleType;
import com.lifegrid.model.enums.TaskStatus;
import com.lifegrid.repository.ActivityRepository;
import com.lifegrid.repository.TaskOccurrenceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskTrackingService {

    private static final Logger log = LoggerFactory.getLogger(TaskTrackingService.class);

    public static final int RECOVERY_LOOKBACK_DAYS = 7;

    private final TaskOccurrenceRepository taskOccurrenceRepository;
    private final ActivityRepository activityRepository;
    private final NotificationService notificationService;

    public static final ZoneId KOLKATA_ZONE = ZoneId.of("Asia/Kolkata");

    public TaskTrackingService(TaskOccurrenceRepository taskOccurrenceRepository,
                               ActivityRepository activityRepository,
                               NotificationService notificationService) {
        this.taskOccurrenceRepository = taskOccurrenceRepository;
        this.activityRepository = activityRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public List<TaskOccurrenceDto> getTasksForDate(User user, LocalDate date) {
        // 1. Ensure occurrences are generated for this date
        generateOccurrencesForDate(user, date);

        // 2. Auto-detect missed tasks for today or earlier
        LocalDate today = LocalDate.now(KOLKATA_ZONE);
        LocalTime nowTime = LocalTime.now(KOLKATA_ZONE);

        List<TaskOccurrence> tasks = taskOccurrenceRepository.findByUserAndOccurrenceDateOrderByScheduledStartTimeAsc(user, date);

        for (TaskOccurrence task : tasks) {
            if (task.getStatus() == TaskStatus.PENDING) {
                if (date.isBefore(today) || (date.isEqual(today) && task.getScheduledEndTime().isBefore(nowTime))) {
                    task.setStatus(TaskStatus.MISSED);
                    taskOccurrenceRepository.save(task);
                    log.info("Task id {} for activity '{}' marked MISSED on date request", task.getId(), task.getActivity().getTitle());
                    notificationService.sendTaskNotification(task, NotificationEventType.TASK_MISSED);
                }
            }
        }

        return tasks.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Transactional
    public void generateOccurrencesForDate(User user, LocalDate date) {
        List<Activity> activities = activityRepository.findByUserAndActiveTrue(user);
        String dayOfWeek = date.getDayOfWeek().name();

        for (Activity activity : activities) {
            generateOccurrenceIfApplicable(activity, user, date, dayOfWeek);
        }
    }

    @Transactional
    public void generateOccurrencesForDateForAllActiveActivities(LocalDate date) {
        List<Activity> activities = activityRepository.findByActiveTrue();
        String dayOfWeek = date.getDayOfWeek().name();

        for (Activity activity : activities) {
            generateOccurrenceIfApplicable(activity, activity.getUser(), date, dayOfWeek);
        }
    }

    private void generateOccurrenceIfApplicable(Activity activity, User user, LocalDate date, String dayOfWeek) {
        if (shouldGenerateOccurrence(activity, date, dayOfWeek)) {
            boolean exists = taskOccurrenceRepository.existsByUserAndActivityAndOccurrenceDate(user, activity, date);
            if (!exists) {
                TaskOccurrence occurrence = TaskOccurrence.builder()
                        .user(user)
                        .activity(activity)
                        .occurrenceDate(date)
                        .scheduledStartTime(activity.getStartTime())
                        .scheduledEndTime(activity.getEndTime())
                        .status(TaskStatus.PENDING)
                        .missedAlertSent(false)
                        .reminderAlertSent(false)
                        .completionAlertSent(false)
                        .lateCompletionAlertSent(false)
                        .build();

                taskOccurrenceRepository.save(occurrence);
                log.info("Generated TaskOccurrence for Activity '{}' (ID: {}) on Date: {}",
                        activity.getTitle(), activity.getId(), date);
            }
        }
    }

    private boolean shouldGenerateOccurrence(Activity activity, LocalDate date, String dayOfWeek) {
        if (activity.getStartDate() != null && date.isBefore(activity.getStartDate())) {
            return false;
        }
        if (activity.getEndDate() != null && date.isAfter(activity.getEndDate())) {
            return false;
        }

        if (activity.getScheduleType() == ScheduleType.TEMPORARY) {
            return activity.getStartDate() != null && activity.getEndDate() != null &&
                    !date.isBefore(activity.getStartDate()) && !date.isAfter(activity.getEndDate());
        }

        if (activity.getDaysOfWeek() == null || activity.getDaysOfWeek().isBlank()) {
            return true;
        }

        List<String> activeDays = Arrays.stream(activity.getDaysOfWeek().split(","))
                .map(String::trim)
                .map(String::toUpperCase)
                .toList();

        return activeDays.contains(dayOfWeek);
    }

    @Transactional
    public TaskOccurrenceDto markTaskStatus(Long taskId, TaskStatus status, User user) {
        TaskOccurrence task = taskOccurrenceRepository.findByIdAndUser(taskId, user)
                .orElseThrow(() -> new IllegalArgumentException("Task not found with id: " + taskId));

        LocalDate today = LocalDate.now(KOLKATA_ZONE);
        LocalTime nowTime = LocalTime.now(KOLKATA_ZONE);

        if (status == TaskStatus.COMPLETED) {
            boolean isLate = task.getOccurrenceDate().isBefore(today) ||
                    (task.getOccurrenceDate().isEqual(today) && task.getScheduledEndTime().isBefore(nowTime));

            if (isLate || task.getStatus() == TaskStatus.MISSED) {
                task.setStatus(TaskStatus.LATE_COMPLETED);
                task.setCompletedAt(LocalDateTime.now(KOLKATA_ZONE));
                TaskOccurrence saved = taskOccurrenceRepository.save(task);
                // Trigger Late Completion Notification automatically if enabled
                notificationService.sendTaskNotification(saved, NotificationEventType.LATE_COMPLETED);
                return mapToDto(saved);
            } else {
                task.setStatus(TaskStatus.COMPLETED);
                task.setCompletedAt(LocalDateTime.now(KOLKATA_ZONE));
                TaskOccurrence saved = taskOccurrenceRepository.save(task);
                // Trigger Completion Notification automatically if enabled
                notificationService.sendTaskNotification(saved, NotificationEventType.TASK_COMPLETED);
                return mapToDto(saved);
            }
        } else if (status == TaskStatus.PENDING) {
            task.setStatus(TaskStatus.PENDING);
            task.setCompletedAt(null);
            task.setCompletionAlertSent(false);
            task.setLateCompletionAlertSent(false);
        } else {
            task.setStatus(status);
            if (status == TaskStatus.MISSED) {
                notificationService.sendTaskNotification(task, NotificationEventType.TASK_MISSED);
            }
        }

        TaskOccurrence saved = taskOccurrenceRepository.save(task);
        return mapToDto(saved);
    }

    @Transactional
    public TaskOccurrenceDto updateTaskNotes(Long taskId, String notes, User user) {
        TaskOccurrence task = taskOccurrenceRepository.findByIdAndUser(taskId, user)
                .orElseThrow(() -> new IllegalArgumentException("Task not found with id: " + taskId));

        task.setNotes(notes);
        TaskOccurrence saved = taskOccurrenceRepository.save(task);
        return mapToDto(saved);
    }

    /**
     * Periodic background evaluation triggered on startup and every 60 seconds after the previous cycle completes:
     * 1. Recovers recent missed-day occurrences if the backend was temporarily stopped (bounded lookback).
     * 2. Inspects and dispatches Upcoming Reminders.
     * 3. Detects overdue PENDING tasks, transitions them to MISSED, and sends emails.
     * 4. Retries eligible MISSED tasks whose missed email was never sent due to temporary failure or missing credentials.
     */
    @Transactional
    public void checkAndMarkMissedTasksGlobally() {
        checkAndMarkMissedTasksAt(ZonedDateTime.now(KOLKATA_ZONE));
    }

    @Transactional
    public void checkAndMarkMissedTasksAt(ZonedDateTime kolkataNow) {
        LocalDate today = kolkataNow.toLocalDate();
        LocalTime now = kolkataNow.toLocalTime();

        log.info("[SCHEDULER] Inspection cycle started. Timestamp: {} (Asia/Kolkata), emailConfigured: {}",
                kolkataNow, notificationService.areMailCredentialsConfigured());

        if (!notificationService.areMailCredentialsConfigured()) {
            log.warn("[SCHEDULER] SMTP email delivery is not fully configured (MAIL_USERNAME / MAIL_PASSWORD missing or disabled). " +
                    "Missed tasks will still be detected and kept queued for email recovery once configured.");
        }

        // 1. Recover recent occurrences missed during backend downtime (never creates tasks before activity.createdAt)
        LocalDate lookbackStart = today.minusDays(RECOVERY_LOOKBACK_DAYS);
        for (LocalDate d = lookbackStart; d.isBefore(today); d = d.plusDays(1)) {
            generateRecentRecoveryOccurrencesForDate(d);
        }

        // 2. Ensure occurrences exist for all active activities for today
        generateOccurrencesForDateForAllActiveActivities(today);

        // 3. Process Upcoming Reminders for today
        processUpcomingReminders(today, now);

        // 4. Process Overdue Missed Tasks for today or earlier
        processOverdueTasks(today, now);

        // 5. Retry / recover unsent missed-task emails within bounded lookback window
        retryPendingMissedEmailNotifications(today);
    }

    private void generateRecentRecoveryOccurrencesForDate(LocalDate date) {
        List<Activity> activities = activityRepository.findByActiveTrue();
        String dayOfWeek = date.getDayOfWeek().name();

        for (Activity activity : activities) {
            if (activity.getCreatedAt() == null || date.isBefore(activity.getCreatedAt().toLocalDate())) {
                continue;
            }
            generateOccurrenceIfApplicable(activity, activity.getUser(), date, dayOfWeek);
        }
    }

    private void processUpcomingReminders(LocalDate today, LocalTime now) {
        List<TaskOccurrence> pendingNeedingReminder = taskOccurrenceRepository.findPendingTasksNeedingReminder(today, TaskStatus.PENDING);

        for (TaskOccurrence task : pendingNeedingReminder) {
            Activity activity = task.getActivity();
            if (!activity.isNotifyOnUpcoming() || task.isReminderAlertSent()) {
                continue;
            }

            int minutesBefore = activity.getReminderMinutesBefore() > 0 ? activity.getReminderMinutesBefore() : 15;
            LocalTime reminderWindowStart = task.getScheduledStartTime().minusMinutes(minutesBefore);
            LocalTime taskStartTime = task.getScheduledStartTime();

            // Check if current time is within [reminderWindowStart, taskStartTime)
            if (!now.isBefore(reminderWindowStart) && now.isBefore(taskStartTime)) {
                log.info("[SCHEDULER] Triggering UPCOMING_REMINDER for Task ID {} ('{}') scheduled at {}",
                        task.getId(), activity.getTitle(), taskStartTime);
                try {
                    notificationService.sendTaskNotification(task, NotificationEventType.UPCOMING_REMINDER);
                    taskOccurrenceRepository.save(task);
                } catch (Exception e) {
                    log.error("[SCHEDULER] Error sending UPCOMING_REMINDER for Task ID {}: {}", task.getId(), e.getMessage());
                }
            }
        }
    }

    private void processOverdueTasks(LocalDate today, LocalTime now) {
        List<TaskOccurrence> pendingTasks = taskOccurrenceRepository.findPendingTasksForDateOrEarlier(today, TaskStatus.PENDING);
        log.info("[SCHEDULER] Pending activities checked for deadline: {}", pendingTasks.size());

        List<TaskOccurrence> tasksMarkedMissed = new ArrayList<>();

        for (TaskOccurrence task : pendingTasks) {
            boolean isOverdue = task.getOccurrenceDate().isBefore(today) ||
                    (task.getOccurrenceDate().isEqual(today) && task.getScheduledEndTime().isBefore(now));

            log.debug("[SCHEDULER] Deadline comparison -> Task ID {}: date={}, scheduledEndTime={} vs now={} (isOverdue: {})",
                    task.getId(), task.getOccurrenceDate(), task.getScheduledEndTime(), now, isOverdue);

            if (isOverdue) {
                task.setStatus(TaskStatus.MISSED);
                taskOccurrenceRepository.save(task);
                tasksMarkedMissed.add(task);
                log.info("[SCHEDULER] Activity identified as MISSED -> Task ID {} ('{}', date={}). Triggering automatic email notification.",
                        task.getId(), task.getActivity().getTitle(), task.getOccurrenceDate());

                try {
                    notificationService.sendTaskNotification(task, NotificationEventType.TASK_MISSED);
                    taskOccurrenceRepository.save(task);
                } catch (Exception e) {
                    log.error("[SCHEDULER] Error sending TASK_MISSED notification for Task ID {}: {}", task.getId(), e.getMessage());
                }
            }
        }

        List<Long> missedIds = tasksMarkedMissed.stream().map(TaskOccurrence::getId).collect(Collectors.toList());
        log.info("[SCHEDULER] Overdue scan complete. Newly marked MISSED: count={}, IDs={}",
                tasksMarkedMissed.size(), missedIds);
    }

    private void retryPendingMissedEmailNotifications(LocalDate today) {
        LocalDate minDate = today.minusDays(RECOVERY_LOOKBACK_DAYS);
        List<TaskOccurrence> pendingMissedEmails = taskOccurrenceRepository
                .findMissedTasksPendingEmail(minDate, today, TaskStatus.MISSED);

        if (pendingMissedEmails.isEmpty()) {
            log.debug("[SCHEDULER] Recovery/retry queue empty (window: {} to {}).", minDate, today);
            return;
        }

        log.info("[SCHEDULER] Recovery/retry queue: {} MISSED task(s) still awaiting email handoff (window: {} to {}).",
                pendingMissedEmails.size(), minDate, today);

        for (TaskOccurrence task : pendingMissedEmails) {
            try {
                notificationService.sendTaskNotification(task, NotificationEventType.TASK_MISSED);
            } catch (Exception e) {
                log.error("[SCHEDULER] Error during retry/recovery for Task ID {}: {}", task.getId(), e.getMessage());
            }
        }
    }

    public TaskOccurrenceDto mapToDto(TaskOccurrence task) {
        return TaskOccurrenceDto.builder()
                .id(task.getId())
                .activityId(task.getActivity().getId())
                .title(task.getActivity().getTitle())
                .description(task.getActivity().getDescription())
                .category(task.getActivity().getCategory())
                .priority(task.getActivity().getPriority())
                .occurrenceDate(task.getOccurrenceDate())
                .scheduledStartTime(task.getScheduledStartTime())
                .scheduledEndTime(task.getScheduledEndTime())
                .status(task.getStatus())
                .completedAt(task.getCompletedAt())
                .notes(task.getNotes())
                .emailAlert(task.getActivity().isEmailAlert())
                .smsAlert(false)
                .whatsappAlert(false)
                .alarmEnabled(task.getActivity().isAlarmEnabled())
                .alarmMinutesBefore(task.getActivity().getAlarmMinutesBefore())
                .alarmSound(task.getActivity().getAlarmSound())
                .alarmSnoozeMinutes(task.getActivity().getAlarmSnoozeMinutes())
                .alarmVibrationEnabled(task.getActivity().getAlarmVibrationEnabled())
                .build();
    }

    @Transactional
    public List<TaskOccurrenceDto> getUpcomingTasks(User user, int daysAhead) {
        LocalDate today = LocalDate.now(KOLKATA_ZONE);
        int days = daysAhead > 0 && daysAhead <= 30 ? daysAhead : 7;
        LocalDate startDate = today.plusDays(1);
        LocalDate endDate = today.plusDays(days);

        for (LocalDate d = startDate; !d.isAfter(endDate); d = d.plusDays(1)) {
            generateOccurrencesForDate(user, d);
        }

        List<TaskOccurrence> tasks = taskOccurrenceRepository
                .findByUserAndOccurrenceDateBetweenOrderByOccurrenceDateAscScheduledStartTimeAsc(user, startDate, endDate);

        return tasks.stream().map(this::mapToDto).collect(Collectors.toList());
    }
}
