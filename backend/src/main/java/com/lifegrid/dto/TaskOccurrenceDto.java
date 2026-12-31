package com.lifegrid.dto;

import com.lifegrid.model.enums.Priority;
import com.lifegrid.model.enums.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class TaskOccurrenceDto {
    private Long id;
    private Long activityId;
    private String title;
    private String description;
    private String category;
    private Priority priority;
    private LocalDate occurrenceDate;
    private LocalTime scheduledStartTime;
    private LocalTime scheduledEndTime;
    private TaskStatus status;
    private LocalDateTime completedAt;
    private String notes;
    private boolean emailAlert;
    private boolean smsAlert;
    private boolean whatsappAlert;
    private boolean alarmEnabled;
    private int alarmMinutesBefore;
    private String alarmSound;
    private Integer alarmSnoozeMinutes = 5;
    private Boolean alarmVibrationEnabled = true;

    public TaskOccurrenceDto() {}

    public static TaskOccurrenceDtoBuilder builder() {
        return new TaskOccurrenceDtoBuilder();
    }

    public static class TaskOccurrenceDtoBuilder {
        private Long id;
        private Long activityId;
        private String title;
        private String description;
        private String category;
        private Priority priority;
        private LocalDate occurrenceDate;
        private LocalTime scheduledStartTime;
        private LocalTime scheduledEndTime;
        private TaskStatus status;
        private LocalDateTime completedAt;
        private String notes;
        private boolean emailAlert;
        private boolean smsAlert;
        private boolean whatsappAlert;
        private boolean alarmEnabled;
        private int alarmMinutesBefore;
        private String alarmSound;
        private Integer alarmSnoozeMinutes = 5;
        private Boolean alarmVibrationEnabled = true;

        public TaskOccurrenceDtoBuilder id(Long id) { this.id = id; return this; }
        public TaskOccurrenceDtoBuilder activityId(Long activityId) { this.activityId = activityId; return this; }
        public TaskOccurrenceDtoBuilder title(String title) { this.title = title; return this; }
        public TaskOccurrenceDtoBuilder description(String description) { this.description = description; return this; }
        public TaskOccurrenceDtoBuilder category(String category) { this.category = category; return this; }
        public TaskOccurrenceDtoBuilder priority(Priority priority) { this.priority = priority; return this; }
        public TaskOccurrenceDtoBuilder occurrenceDate(LocalDate occurrenceDate) { this.occurrenceDate = occurrenceDate; return this; }
        public TaskOccurrenceDtoBuilder scheduledStartTime(LocalTime scheduledStartTime) { this.scheduledStartTime = scheduledStartTime; return this; }
        public TaskOccurrenceDtoBuilder scheduledEndTime(LocalTime scheduledEndTime) { this.scheduledEndTime = scheduledEndTime; return this; }
        public TaskOccurrenceDtoBuilder status(TaskStatus status) { this.status = status; return this; }
        public TaskOccurrenceDtoBuilder completedAt(LocalDateTime completedAt) { this.completedAt = completedAt; return this; }
        public TaskOccurrenceDtoBuilder notes(String notes) { this.notes = notes; return this; }
        public TaskOccurrenceDtoBuilder emailAlert(boolean emailAlert) { this.emailAlert = emailAlert; return this; }
        public TaskOccurrenceDtoBuilder smsAlert(boolean smsAlert) { this.smsAlert = smsAlert; return this; }
        public TaskOccurrenceDtoBuilder whatsappAlert(boolean whatsappAlert) { this.whatsappAlert = whatsappAlert; return this; }
        public TaskOccurrenceDtoBuilder alarmEnabled(boolean alarmEnabled) { this.alarmEnabled = alarmEnabled; return this; }
        public TaskOccurrenceDtoBuilder alarmMinutesBefore(int alarmMinutesBefore) { this.alarmMinutesBefore = alarmMinutesBefore; return this; }
        public TaskOccurrenceDtoBuilder alarmSound(String alarmSound) { this.alarmSound = alarmSound; return this; }
        public TaskOccurrenceDtoBuilder alarmSnoozeMinutes(Integer alarmSnoozeMinutes) { this.alarmSnoozeMinutes = alarmSnoozeMinutes; return this; }
        public TaskOccurrenceDtoBuilder alarmVibrationEnabled(Boolean alarmVibrationEnabled) { this.alarmVibrationEnabled = alarmVibrationEnabled; return this; }

        public TaskOccurrenceDto build() {
            TaskOccurrenceDto d = new TaskOccurrenceDto();
            d.id = this.id;
            d.activityId = this.activityId;
            d.title = this.title;
            d.description = this.description;
            d.category = this.category;
            d.priority = this.priority;
            d.occurrenceDate = this.occurrenceDate;
            d.scheduledStartTime = this.scheduledStartTime;
            d.scheduledEndTime = this.scheduledEndTime;
            d.status = this.status;
            d.completedAt = this.completedAt;
            d.notes = this.notes;
            d.emailAlert = this.emailAlert;
            d.smsAlert = this.smsAlert;
            d.whatsappAlert = this.whatsappAlert;
            d.alarmEnabled = this.alarmEnabled;
            d.alarmMinutesBefore = this.alarmMinutesBefore;
            d.alarmSound = this.alarmSound;
            d.alarmSnoozeMinutes = (this.alarmSnoozeMinutes != null && this.alarmSnoozeMinutes > 0) ? this.alarmSnoozeMinutes : 5;
            d.alarmVibrationEnabled = this.alarmVibrationEnabled != null ? this.alarmVibrationEnabled : true;
            return d;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getActivityId() { return activityId; }
    public void setActivityId(Long activityId) { this.activityId = activityId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public LocalDate getOccurrenceDate() { return occurrenceDate; }
    public void setOccurrenceDate(LocalDate occurrenceDate) { this.occurrenceDate = occurrenceDate; }

    public LocalTime getScheduledStartTime() { return scheduledStartTime; }
    public void setScheduledStartTime(LocalTime scheduledStartTime) { this.scheduledStartTime = scheduledStartTime; }

    public LocalTime getScheduledEndTime() { return scheduledEndTime; }
    public void setScheduledEndTime(LocalTime scheduledEndTime) { this.scheduledEndTime = scheduledEndTime; }

    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public boolean isEmailAlert() { return emailAlert; }
    public void setEmailAlert(boolean emailAlert) { this.emailAlert = emailAlert; }

    public boolean isSmsAlert() { return smsAlert; }
    public void setSmsAlert(boolean smsAlert) { this.smsAlert = smsAlert; }

    public boolean isWhatsappAlert() { return whatsappAlert; }
    public void setWhatsappAlert(boolean whatsappAlert) { this.whatsappAlert = whatsappAlert; }

    public boolean isAlarmEnabled() { return alarmEnabled; }
    public void setAlarmEnabled(boolean alarmEnabled) { this.alarmEnabled = alarmEnabled; }

    public int getAlarmMinutesBefore() { return alarmMinutesBefore; }
    public void setAlarmMinutesBefore(int alarmMinutesBefore) { this.alarmMinutesBefore = alarmMinutesBefore; }

    public String getAlarmSound() { return alarmSound != null ? alarmSound : "gentle_chime"; }
    public void setAlarmSound(String alarmSound) { this.alarmSound = alarmSound; }

    public Integer getAlarmSnoozeMinutes() { return (alarmSnoozeMinutes != null && alarmSnoozeMinutes > 0) ? alarmSnoozeMinutes : 5; }
    public void setAlarmSnoozeMinutes(Integer alarmSnoozeMinutes) { this.alarmSnoozeMinutes = (alarmSnoozeMinutes != null && alarmSnoozeMinutes > 0) ? alarmSnoozeMinutes : 5; }

    public Boolean getAlarmVibrationEnabled() { return alarmVibrationEnabled != null ? alarmVibrationEnabled : true; }
    public void setAlarmVibrationEnabled(Boolean alarmVibrationEnabled) { this.alarmVibrationEnabled = alarmVibrationEnabled != null ? alarmVibrationEnabled : true; }
}
