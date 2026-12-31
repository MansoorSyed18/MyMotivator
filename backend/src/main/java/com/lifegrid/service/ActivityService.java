package com.lifegrid.service;

import com.lifegrid.dto.ActivityDto;
import com.lifegrid.dto.BulkDeleteResponseDto;
import com.lifegrid.model.Activity;
import com.lifegrid.model.TaskOccurrence;
import com.lifegrid.model.User;
import com.lifegrid.model.enums.ScheduleType;
import com.lifegrid.model.enums.TaskStatus;
import com.lifegrid.repository.ActivityRepository;
import com.lifegrid.repository.TaskOccurrenceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class ActivityService {

    private static final Logger log = LoggerFactory.getLogger(ActivityService.class);
    private static final ZoneId KOLKATA_ZONE = ZoneId.of("Asia/Kolkata");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final ActivityRepository activityRepository;
    private final TaskOccurrenceRepository taskOccurrenceRepository;
    private final NotificationTemplateEngine templateEngine;

    public ActivityService(ActivityRepository activityRepository,
                           TaskOccurrenceRepository taskOccurrenceRepository,
                           NotificationTemplateEngine templateEngine) {
        this.activityRepository = activityRepository;
        this.taskOccurrenceRepository = taskOccurrenceRepository;
        this.templateEngine = templateEngine;
    }

    @Transactional
    public ActivityDto createActivity(ActivityDto dto, User user) {
        validateActivityTiming(dto);
        validateTemplates(dto);
        validateRecipientSettings(dto);

        String days = dto.getDaysOfWeek();
        if (dto.getScheduleType() == ScheduleType.FIXED_WEEKLY && (days == null || days.isBlank())) {
            days = "MONDAY,TUESDAY,WEDNESDAY,THURSDAY,FRIDAY,SATURDAY,SUNDAY";
        }

        Activity activity = Activity.builder()
                .user(user)
                .title(dto.getTitle().trim())
                .description(dto.getDescription())
                .category(dto.getCategory() != null ? dto.getCategory().trim() : "General")
                .priority(dto.getPriority())
                .scheduleType(dto.getScheduleType())
                .daysOfWeek(days)
                .startTime(dto.getStartTime())
                .endTime(dto.getEndTime())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .emailAlert(dto.isEmailAlert())
                .smsAlert(false)
                .whatsappAlert(false)
                .notifyOnMissed(dto.isNotifyOnMissed())
                .notifyOnUpcoming(dto.isNotifyOnUpcoming())
                .notifyOnCompletion(dto.isNotifyOnCompletion())
                .notifyOnLateCompletion(dto.isNotifyOnLateCompletion())
                .reminderMinutesBefore(dto.getReminderMinutesBefore() > 0 ? dto.getReminderMinutesBefore() : 15)
                .emailRecipientType(dto.getEmailRecipientType() != null ? dto.getEmailRecipientType().toUpperCase() : "COMMON")
                .customRecipientEmail(dto.getCustomRecipientEmail() != null && !dto.getCustomRecipientEmail().isBlank()
                        ? dto.getCustomRecipientEmail().trim() : null)
                .customMissedTemplate(dto.getCustomMissedTemplate())
                .customUpcomingTemplate(dto.getCustomUpcomingTemplate())
                .customCompletedTemplate(dto.getCustomCompletedTemplate())
                .customLateTemplate(dto.getCustomLateTemplate())
                .alarmEnabled(dto.isAlarmEnabled())
                .alarmMinutesBefore(dto.getAlarmMinutesBefore() >= 0 ? dto.getAlarmMinutesBefore() : 0)
                .alarmSound(dto.getAlarmSound() != null ? dto.getAlarmSound() : "gentle_chime")
                .alarmSnoozeMinutes(dto.getAlarmSnoozeMinutes() != null && dto.getAlarmSnoozeMinutes() > 0 ? dto.getAlarmSnoozeMinutes() : 5)
                .alarmVibrationEnabled(dto.getAlarmVibrationEnabled() != null ? dto.getAlarmVibrationEnabled() : true)
                .active(true)
                .build();

        Activity saved = activityRepository.save(activity);

        // Instantly generate today's occurrence so it is tracked right away
        LocalDate today = LocalDate.now(KOLKATA_ZONE);
        String dayOfWeek = today.getDayOfWeek().name();
        if (shouldGenerateOccurrence(saved, today, dayOfWeek)) {
            boolean exists = taskOccurrenceRepository.existsByUserAndActivityAndOccurrenceDate(user, saved, today);
            if (!exists) {
                TaskOccurrence occurrence = TaskOccurrence.builder()
                        .user(user)
                        .activity(saved)
                        .occurrenceDate(today)
                        .scheduledStartTime(saved.getStartTime())
                        .scheduledEndTime(saved.getEndTime())
                        .status(TaskStatus.PENDING)
                        .missedAlertSent(false)
                        .reminderAlertSent(false)
                        .completionAlertSent(false)
                        .lateCompletionAlertSent(false)
                        .build();
                taskOccurrenceRepository.save(occurrence);
                log.info("Immediate occurrence generated for newly created Activity '{}' (ID: {}) for today: {}",
                        saved.getTitle(), saved.getId(), today);
            }
        }

        return mapToDto(saved);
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

    @Transactional(readOnly = true)
    public List<ActivityDto> getUserActivities(User user) {
        return activityRepository.findByUserAndActiveTrue(user)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ActivityDto getActivityById(Long id, User user) {
        Activity activity = activityRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Activity not found with id: " + id));
        return mapToDto(activity);
    }

    @Transactional
    public ActivityDto updateActivity(Long id, ActivityDto dto, User user) {
        Activity activity = activityRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Activity not found with id: " + id));

        validateActivityTiming(dto);
        validateTemplates(dto);
        validateRecipientSettings(dto);

        activity.setTitle(dto.getTitle().trim());
        activity.setDescription(dto.getDescription());
        activity.setCategory(dto.getCategory() != null ? dto.getCategory().trim() : "General");
        activity.setPriority(dto.getPriority());
        activity.setScheduleType(dto.getScheduleType());
        activity.setDaysOfWeek(dto.getDaysOfWeek());
        activity.setStartTime(dto.getStartTime());
        activity.setEndTime(dto.getEndTime());
        activity.setStartDate(dto.getStartDate());
        activity.setEndDate(dto.getEndDate());
        activity.setEmailAlert(dto.isEmailAlert());
        activity.setSmsAlert(false);
        activity.setWhatsappAlert(false);
        activity.setNotifyOnMissed(dto.isNotifyOnMissed());
        activity.setNotifyOnUpcoming(dto.isNotifyOnUpcoming());
        activity.setNotifyOnCompletion(dto.isNotifyOnCompletion());
        activity.setNotifyOnLateCompletion(dto.isNotifyOnLateCompletion());
        activity.setReminderMinutesBefore(dto.getReminderMinutesBefore() > 0 ? dto.getReminderMinutesBefore() : 15);
        activity.setEmailRecipientType(dto.getEmailRecipientType() != null ? dto.getEmailRecipientType().toUpperCase() : "COMMON");
        activity.setCustomRecipientEmail(dto.getCustomRecipientEmail() != null && !dto.getCustomRecipientEmail().isBlank()
                ? dto.getCustomRecipientEmail().trim() : null);
        activity.setCustomMissedTemplate(dto.getCustomMissedTemplate());
        activity.setCustomUpcomingTemplate(dto.getCustomUpcomingTemplate());
        activity.setCustomCompletedTemplate(dto.getCustomCompletedTemplate());
        activity.setCustomLateTemplate(dto.getCustomLateTemplate());
        activity.setAlarmEnabled(dto.isAlarmEnabled());
        activity.setAlarmMinutesBefore(dto.getAlarmMinutesBefore() >= 0 ? dto.getAlarmMinutesBefore() : 0);
        activity.setAlarmSound(dto.getAlarmSound() != null ? dto.getAlarmSound() : "gentle_chime");
        activity.setAlarmSnoozeMinutes(dto.getAlarmSnoozeMinutes() != null && dto.getAlarmSnoozeMinutes() > 0 ? dto.getAlarmSnoozeMinutes() : 5);
        activity.setAlarmVibrationEnabled(dto.getAlarmVibrationEnabled() != null ? dto.getAlarmVibrationEnabled() : true);
        activity.setActive(dto.isActive());

        Activity updated = activityRepository.save(activity);
        return mapToDto(updated);
    }

    @Transactional
    public void deleteActivity(Long id, User user) {
        Activity activity = activityRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Activity not found with id: " + id));

        activity.setActive(false);
        activityRepository.save(activity);
        cleanFuturePendingOccurrences(activity, user);
    }

    @Transactional
    public BulkDeleteResponseDto deleteActivities(List<Long> ids, User user) {
        if (ids == null || ids.isEmpty()) {
            return new BulkDeleteResponseDto(0, "No schedule IDs provided for deletion");
        }
        int deletedCount = 0;
        for (Long id : ids) {
            Optional<Activity> opt = activityRepository.findByIdAndUser(id, user);
            if (opt.isPresent()) {
                Activity activity = opt.get();
                if (activity.isActive()) {
                    activity.setActive(false);
                    activityRepository.save(activity);
                    deletedCount++;
                    cleanFuturePendingOccurrences(activity, user);
                }
            }
        }
        return new BulkDeleteResponseDto(deletedCount, "Successfully deleted " + deletedCount + " schedule(s)");
    }

    private void cleanFuturePendingOccurrences(Activity activity, User user) {
        LocalDate today = LocalDate.now(KOLKATA_ZONE);
        LocalTime nowTime = LocalTime.now(KOLKATA_ZONE);

        List<TaskOccurrence> occurrences = taskOccurrenceRepository.findByUserAndActivity(user, activity);
        for (TaskOccurrence occ : occurrences) {
            // Strictly preserve historical records (COMPLETED, LATE_COMPLETED, MISSED, or past days)
            if (occ.getStatus() == TaskStatus.PENDING) {
                if (occ.getOccurrenceDate().isAfter(today) ||
                        (occ.getOccurrenceDate().isEqual(today) && occ.getScheduledStartTime().isAfter(nowTime))) {
                    taskOccurrenceRepository.delete(occ);
                }
            }
        }
    }

    private void validateActivityTiming(ActivityDto dto) {
        if (dto.getStartTime() == null || dto.getEndTime() == null) {
            throw new IllegalArgumentException("Start time and End time are required");
        }
        if (dto.getEndTime().isBefore(dto.getStartTime()) || dto.getEndTime().equals(dto.getStartTime())) {
            throw new IllegalArgumentException("End time must be after Start time");
        }
    }

    private void validateTemplates(ActivityDto dto) {
        templateEngine.validateTemplate(dto.getCustomMissedTemplate());
        templateEngine.validateTemplate(dto.getCustomUpcomingTemplate());
        templateEngine.validateTemplate(dto.getCustomCompletedTemplate());
        templateEngine.validateTemplate(dto.getCustomLateTemplate());
    }

    private void validateRecipientSettings(ActivityDto dto) {
        if (dto.isEmailAlert() && "CUSTOM".equalsIgnoreCase(dto.getEmailRecipientType())) {
            if (dto.getCustomRecipientEmail() == null || dto.getCustomRecipientEmail().isBlank()) {
                throw new IllegalArgumentException("Custom recipient email address is required when Custom email recipient is selected");
            }
            String email = dto.getCustomRecipientEmail().trim();
            if (!isValidEmail(email)) {
                throw new IllegalArgumentException("Custom recipient email address is invalid: " + dto.getCustomRecipientEmail());
            }
        }
    }

    private boolean isValidEmail(String email) {
        if (email == null || email.isBlank()) return false;
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public ActivityDto mapToDto(Activity activity) {
        return ActivityDto.builder()
                .id(activity.getId())
                .title(activity.getTitle())
                .description(activity.getDescription())
                .category(activity.getCategory())
                .priority(activity.getPriority())
                .scheduleType(activity.getScheduleType())
                .daysOfWeek(activity.getDaysOfWeek())
                .startTime(activity.getStartTime())
                .endTime(activity.getEndTime())
                .startDate(activity.getStartDate())
                .endDate(activity.getEndDate())
                .emailAlert(activity.isEmailAlert())
                .smsAlert(false)
                .whatsappAlert(false)
                .notifyOnMissed(activity.isNotifyOnMissed())
                .notifyOnUpcoming(activity.isNotifyOnUpcoming())
                .notifyOnCompletion(activity.isNotifyOnCompletion())
                .notifyOnLateCompletion(activity.isNotifyOnLateCompletion())
                .reminderMinutesBefore(activity.getReminderMinutesBefore())
                .emailRecipientType(activity.getEmailRecipientType())
                .customRecipientEmail(activity.getCustomRecipientEmail())
                .customMissedTemplate(activity.getCustomMissedTemplate())
                .customUpcomingTemplate(activity.getCustomUpcomingTemplate())
                .customCompletedTemplate(activity.getCustomCompletedTemplate())
                .customLateTemplate(activity.getCustomLateTemplate())
                .alarmEnabled(activity.isAlarmEnabled())
                .alarmMinutesBefore(activity.getAlarmMinutesBefore())
                .alarmSound(activity.getAlarmSound())
                .alarmSnoozeMinutes(activity.getAlarmSnoozeMinutes())
                .alarmVibrationEnabled(activity.getAlarmVibrationEnabled())
                .active(activity.isActive())
                .build();
    }
}
