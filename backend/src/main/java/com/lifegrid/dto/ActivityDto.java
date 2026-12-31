package com.lifegrid.dto;

import com.lifegrid.model.enums.Priority;
import com.lifegrid.model.enums.ScheduleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public class ActivityDto {
    private Long id;

    @NotBlank(message = "Title is required")
    private String title;

    private String description;
    private String category;
    private Priority priority = Priority.MEDIUM;
    private ScheduleType scheduleType = ScheduleType.FIXED_WEEKLY;
    private String daysOfWeek;

    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    private LocalTime endTime;

    private LocalDate startDate;
    private LocalDate endDate;

    // Delivery channels
    private boolean emailAlert = true;
    private boolean smsAlert = false;
    private boolean whatsappAlert = false;

    // Event toggles
    private boolean notifyOnMissed = true;
    private boolean notifyOnUpcoming = false;
    private boolean notifyOnCompletion = false;
    private boolean notifyOnLateCompletion = false;
    private int reminderMinutesBefore = 15;

    // Mobile / Browser Alarm options
    private boolean alarmEnabled = false;
    private int alarmMinutesBefore = 0;
    private String alarmSound = "gentle_chime";
    private Integer alarmSnoozeMinutes = 5;
    private Boolean alarmVibrationEnabled = true;

    // Email recipient selection: COMMON vs CUSTOM
    private String emailRecipientType = "COMMON";

    // Custom recipient email (when emailRecipientType is CUSTOM)
    private String customRecipientEmail;
    private String customRecipientPhone;

    // SMS Recipient mode: COMMON vs CUSTOM
    private String smsRecipientType = "COMMON";
    private String customSmsNumber;

    // WhatsApp Recipient mode: COMMON vs CUSTOM
    private String whatsappRecipientType = "COMMON";
    private String customWhatsappNumber;

    // Custom templates
    private String customMissedTemplate;
    private String customUpcomingTemplate;
    private String customCompletedTemplate;
    private String customLateTemplate;

    private boolean active = true;

    public ActivityDto() {}

    public static ActivityDtoBuilder builder() {
        return new ActivityDtoBuilder();
    }

    public static class ActivityDtoBuilder {
        private Long id;
        private String title;
        private String description;
        private String category;
        private Priority priority = Priority.MEDIUM;
        private ScheduleType scheduleType = ScheduleType.FIXED_WEEKLY;
        private String daysOfWeek;
        private LocalTime startTime;
        private LocalTime endTime;
        private LocalDate startDate;
        private LocalDate endDate;
        private boolean emailAlert = true;
        private boolean smsAlert = false;
        private boolean whatsappAlert = false;
        private boolean notifyOnMissed = true;
        private boolean notifyOnUpcoming = false;
        private boolean notifyOnCompletion = false;
        private boolean notifyOnLateCompletion = false;
        private int reminderMinutesBefore = 15;
        private boolean alarmEnabled = false;
        private int alarmMinutesBefore = 0;
        private String alarmSound = "gentle_chime";
        private Integer alarmSnoozeMinutes = 5;
        private Boolean alarmVibrationEnabled = true;
        private String emailRecipientType = "COMMON";
        private String customRecipientEmail;
        private String customRecipientPhone;
        private String smsRecipientType = "COMMON";
        private String customSmsNumber;
        private String whatsappRecipientType = "COMMON";
        private String customWhatsappNumber;
        private String customMissedTemplate;
        private String customUpcomingTemplate;
        private String customCompletedTemplate;
        private String customLateTemplate;
        private boolean active = true;

        public ActivityDtoBuilder id(Long id) { this.id = id; return this; }
        public ActivityDtoBuilder title(String title) { this.title = title; return this; }
        public ActivityDtoBuilder description(String description) { this.description = description; return this; }
        public ActivityDtoBuilder category(String category) { this.category = category; return this; }
        public ActivityDtoBuilder priority(Priority priority) { this.priority = priority; return this; }
        public ActivityDtoBuilder scheduleType(ScheduleType scheduleType) { this.scheduleType = scheduleType; return this; }
        public ActivityDtoBuilder daysOfWeek(String daysOfWeek) { this.daysOfWeek = daysOfWeek; return this; }
        public ActivityDtoBuilder startTime(LocalTime startTime) { this.startTime = startTime; return this; }
        public ActivityDtoBuilder endTime(LocalTime endTime) { this.endTime = endTime; return this; }
        public ActivityDtoBuilder startDate(LocalDate startDate) { this.startDate = startDate; return this; }
        public ActivityDtoBuilder endDate(LocalDate endDate) { this.endDate = endDate; return this; }
        public ActivityDtoBuilder emailAlert(boolean emailAlert) { this.emailAlert = emailAlert; return this; }
        public ActivityDtoBuilder smsAlert(boolean smsAlert) { this.smsAlert = smsAlert; return this; }
        public ActivityDtoBuilder whatsappAlert(boolean whatsappAlert) { this.whatsappAlert = whatsappAlert; return this; }
        public ActivityDtoBuilder notifyOnMissed(boolean notifyOnMissed) { this.notifyOnMissed = notifyOnMissed; return this; }
        public ActivityDtoBuilder notifyOnUpcoming(boolean notifyOnUpcoming) { this.notifyOnUpcoming = notifyOnUpcoming; return this; }
        public ActivityDtoBuilder notifyOnCompletion(boolean notifyOnCompletion) { this.notifyOnCompletion = notifyOnCompletion; return this; }
        public ActivityDtoBuilder notifyOnLateCompletion(boolean notifyOnLateCompletion) { this.notifyOnLateCompletion = notifyOnLateCompletion; return this; }
        public ActivityDtoBuilder reminderMinutesBefore(int reminderMinutesBefore) { this.reminderMinutesBefore = reminderMinutesBefore; return this; }
        public ActivityDtoBuilder alarmEnabled(boolean alarmEnabled) { this.alarmEnabled = alarmEnabled; return this; }
        public ActivityDtoBuilder alarmMinutesBefore(int alarmMinutesBefore) { this.alarmMinutesBefore = alarmMinutesBefore; return this; }
        public ActivityDtoBuilder alarmSound(String alarmSound) { this.alarmSound = alarmSound; return this; }
        public ActivityDtoBuilder alarmSnoozeMinutes(Integer alarmSnoozeMinutes) { this.alarmSnoozeMinutes = alarmSnoozeMinutes; return this; }
        public ActivityDtoBuilder alarmVibrationEnabled(Boolean alarmVibrationEnabled) { this.alarmVibrationEnabled = alarmVibrationEnabled; return this; }
        public ActivityDtoBuilder emailRecipientType(String emailRecipientType) { this.emailRecipientType = emailRecipientType; return this; }
        public ActivityDtoBuilder customRecipientEmail(String customRecipientEmail) { this.customRecipientEmail = customRecipientEmail; return this; }
        public ActivityDtoBuilder customRecipientPhone(String customRecipientPhone) { this.customRecipientPhone = customRecipientPhone; return this; }
        public ActivityDtoBuilder smsRecipientType(String smsRecipientType) { this.smsRecipientType = smsRecipientType; return this; }
        public ActivityDtoBuilder customSmsNumber(String customSmsNumber) { this.customSmsNumber = customSmsNumber; return this; }
        public ActivityDtoBuilder whatsappRecipientType(String whatsappRecipientType) { this.whatsappRecipientType = whatsappRecipientType; return this; }
        public ActivityDtoBuilder customWhatsappNumber(String customWhatsappNumber) { this.customWhatsappNumber = customWhatsappNumber; return this; }
        public ActivityDtoBuilder customMissedTemplate(String customMissedTemplate) { this.customMissedTemplate = customMissedTemplate; return this; }
        public ActivityDtoBuilder customUpcomingTemplate(String customUpcomingTemplate) { this.customUpcomingTemplate = customUpcomingTemplate; return this; }
        public ActivityDtoBuilder customCompletedTemplate(String customCompletedTemplate) { this.customCompletedTemplate = customCompletedTemplate; return this; }
        public ActivityDtoBuilder customLateTemplate(String customLateTemplate) { this.customLateTemplate = customLateTemplate; return this; }
        public ActivityDtoBuilder active(boolean active) { this.active = active; return this; }

        public ActivityDto build() {
            ActivityDto d = new ActivityDto();
            d.id = this.id;
            d.title = this.title;
            d.description = this.description;
            d.category = this.category;
            d.priority = this.priority;
            d.scheduleType = this.scheduleType;
            d.daysOfWeek = this.daysOfWeek;
            d.startTime = this.startTime;
            d.endTime = this.endTime;
            d.startDate = this.startDate;
            d.endDate = this.endDate;
            d.emailAlert = this.emailAlert;
            d.smsAlert = this.smsAlert;
            d.whatsappAlert = this.whatsappAlert;
            d.notifyOnMissed = this.notifyOnMissed;
            d.notifyOnUpcoming = this.notifyOnUpcoming;
            d.notifyOnCompletion = this.notifyOnCompletion;
            d.notifyOnLateCompletion = this.notifyOnLateCompletion;
            d.reminderMinutesBefore = this.reminderMinutesBefore;
            d.alarmEnabled = this.alarmEnabled;
            d.alarmMinutesBefore = this.alarmMinutesBefore;
            d.alarmSound = this.alarmSound != null ? this.alarmSound : "gentle_chime";
            d.alarmSnoozeMinutes = (this.alarmSnoozeMinutes != null && this.alarmSnoozeMinutes > 0) ? this.alarmSnoozeMinutes : 5;
            d.alarmVibrationEnabled = this.alarmVibrationEnabled != null ? this.alarmVibrationEnabled : true;
            d.emailRecipientType = this.emailRecipientType != null ? this.emailRecipientType : "COMMON";
            d.customRecipientEmail = this.customRecipientEmail;
            d.customRecipientPhone = this.customRecipientPhone;
            d.smsRecipientType = this.smsRecipientType != null ? this.smsRecipientType : "COMMON";
            d.customSmsNumber = this.customSmsNumber;
            d.whatsappRecipientType = this.whatsappRecipientType != null ? this.whatsappRecipientType : "COMMON";
            d.customWhatsappNumber = this.customWhatsappNumber;
            d.customMissedTemplate = this.customMissedTemplate;
            d.customUpcomingTemplate = this.customUpcomingTemplate;
            d.customCompletedTemplate = this.customCompletedTemplate;
            d.customLateTemplate = this.customLateTemplate;
            d.active = this.active;
            return d;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public ScheduleType getScheduleType() { return scheduleType; }
    public void setScheduleType(ScheduleType scheduleType) { this.scheduleType = scheduleType; }

    public String getDaysOfWeek() { return daysOfWeek; }
    public void setDaysOfWeek(String daysOfWeek) { this.daysOfWeek = daysOfWeek; }

    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }

    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public boolean isEmailAlert() { return emailAlert; }
    public void setEmailAlert(boolean emailAlert) { this.emailAlert = emailAlert; }

    public boolean isSmsAlert() { return smsAlert; }
    public void setSmsAlert(boolean smsAlert) { this.smsAlert = smsAlert; }

    public boolean isWhatsappAlert() { return whatsappAlert; }
    public void setWhatsappAlert(boolean whatsappAlert) { this.whatsappAlert = whatsappAlert; }

    public boolean isNotifyOnMissed() { return notifyOnMissed; }
    public void setNotifyOnMissed(boolean notifyOnMissed) { this.notifyOnMissed = notifyOnMissed; }

    public boolean isNotifyOnUpcoming() { return notifyOnUpcoming; }
    public void setNotifyOnUpcoming(boolean notifyOnUpcoming) { this.notifyOnUpcoming = notifyOnUpcoming; }

    public boolean isNotifyOnCompletion() { return notifyOnCompletion; }
    public void setNotifyOnCompletion(boolean notifyOnCompletion) { this.notifyOnCompletion = notifyOnCompletion; }

    public boolean isNotifyOnLateCompletion() { return notifyOnLateCompletion; }
    public void setNotifyOnLateCompletion(boolean notifyOnLateCompletion) { this.notifyOnLateCompletion = notifyOnLateCompletion; }

    public int getReminderMinutesBefore() { return reminderMinutesBefore; }
    public void setReminderMinutesBefore(int reminderMinutesBefore) { this.reminderMinutesBefore = reminderMinutesBefore; }

    public String getEmailRecipientType() { return emailRecipientType != null ? emailRecipientType : "COMMON"; }
    public void setEmailRecipientType(String emailRecipientType) { this.emailRecipientType = emailRecipientType != null ? emailRecipientType : "COMMON"; }

    public String getCustomRecipientEmail() { return customRecipientEmail; }
    public void setCustomRecipientEmail(String customRecipientEmail) { this.customRecipientEmail = customRecipientEmail; }

    public String getCustomRecipientPhone() { return customRecipientPhone; }
    public void setCustomRecipientPhone(String customRecipientPhone) { this.customRecipientPhone = customRecipientPhone; }

    public String getSmsRecipientType() { return smsRecipientType != null ? smsRecipientType : "COMMON"; }
    public void setSmsRecipientType(String smsRecipientType) { this.smsRecipientType = smsRecipientType != null ? smsRecipientType : "COMMON"; }

    public String getCustomSmsNumber() { return customSmsNumber; }
    public void setCustomSmsNumber(String customSmsNumber) { this.customSmsNumber = customSmsNumber; }

    public String getWhatsappRecipientType() { return whatsappRecipientType != null ? whatsappRecipientType : "COMMON"; }
    public void setWhatsappRecipientType(String whatsappRecipientType) { this.whatsappRecipientType = whatsappRecipientType != null ? whatsappRecipientType : "COMMON"; }

    public String getCustomWhatsappNumber() { return customWhatsappNumber; }
    public void setCustomWhatsappNumber(String customWhatsappNumber) { this.customWhatsappNumber = customWhatsappNumber; }

    public String getCustomMissedTemplate() { return customMissedTemplate; }
    public void setCustomMissedTemplate(String customMissedTemplate) { this.customMissedTemplate = customMissedTemplate; }

    public String getCustomUpcomingTemplate() { return customUpcomingTemplate; }
    public void setCustomUpcomingTemplate(String customUpcomingTemplate) { this.customUpcomingTemplate = customUpcomingTemplate; }

    public String getCustomCompletedTemplate() { return customCompletedTemplate; }
    public void setCustomCompletedTemplate(String customCompletedTemplate) { this.customCompletedTemplate = customCompletedTemplate; }

    public String getCustomLateTemplate() { return customLateTemplate; }
    public void setCustomLateTemplate(String customLateTemplate) { this.customLateTemplate = customLateTemplate; }

    public boolean isAlarmEnabled() { return alarmEnabled; }
    public void setAlarmEnabled(boolean alarmEnabled) { this.alarmEnabled = alarmEnabled; }

    public int getAlarmMinutesBefore() { return alarmMinutesBefore; }
    public void setAlarmMinutesBefore(int alarmMinutesBefore) { this.alarmMinutesBefore = alarmMinutesBefore; }

    public String getAlarmSound() { return alarmSound != null ? alarmSound : "gentle_chime"; }
    public void setAlarmSound(String alarmSound) { this.alarmSound = alarmSound != null ? alarmSound : "gentle_chime"; }

    public Integer getAlarmSnoozeMinutes() { return (alarmSnoozeMinutes != null && alarmSnoozeMinutes > 0) ? alarmSnoozeMinutes : 5; }
    public void setAlarmSnoozeMinutes(Integer alarmSnoozeMinutes) { this.alarmSnoozeMinutes = (alarmSnoozeMinutes != null && alarmSnoozeMinutes > 0) ? alarmSnoozeMinutes : 5; }

    public Boolean getAlarmVibrationEnabled() { return alarmVibrationEnabled != null ? alarmVibrationEnabled : true; }
    public void setAlarmVibrationEnabled(Boolean alarmVibrationEnabled) { this.alarmVibrationEnabled = alarmVibrationEnabled != null ? alarmVibrationEnabled : true; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
