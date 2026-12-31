package com.lifegrid.model;

import com.lifegrid.model.enums.Priority;
import com.lifegrid.model.enums.ScheduleType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "activities")
public class Activity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(length = 500)
    private String description;

    @Column(length = 50)
    private String category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Priority priority = Priority.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ScheduleType scheduleType = ScheduleType.FIXED_WEEKLY;

    @Column(length = 100)
    private String daysOfWeek;

    @Column(nullable = false)
    private LocalTime startTime;

    @Column(nullable = false)
    private LocalTime endTime;

    private LocalDate startDate;
    private LocalDate endDate;

    // Delivery channel toggles
    private boolean emailAlert = true;
    private boolean smsAlert = false;
    private boolean whatsappAlert = false;

    // Event notification preferences
    private boolean notifyOnMissed = true;
    private boolean notifyOnUpcoming = false;
    private boolean notifyOnCompletion = false;
    private boolean notifyOnLateCompletion = false;
    private int reminderMinutesBefore = 15;

    // Mobile / Browser Alarm configuration
    private boolean alarmEnabled = false;
    private int alarmMinutesBefore = 0; // 0 = at start time, 5/10/15/30 = minutes before
    @Column(length = 50)
    private String alarmSound = "gentle_chime";
    private Integer alarmSnoozeMinutes = 5;
    private Boolean alarmVibrationEnabled = true;

    // Email Recipient mode: COMMON (account-level) vs CUSTOM (schedule-level)
    @Column(length = 20)
    private String emailRecipientType = "COMMON";

    // Schedule-level recipient overrides (falls back to User account contact if null/blank)
    @Column(length = 150)
    private String customRecipientEmail;

    @Column(length = 50)
    private String customRecipientPhone;

    // SMS Recipient mode: COMMON (account-level) vs CUSTOM (schedule-level)
    @Column(length = 20)
    private String smsRecipientType = "COMMON";

    @Column(length = 30)
    private String customSmsNumber;

    // WhatsApp Recipient mode: COMMON (account-level) vs CUSTOM (schedule-level)
    @Column(length = 20)
    private String whatsappRecipientType = "COMMON";

    @Column(length = 30)
    private String customWhatsappNumber;

    // Custom task message templates with dynamic placeholders
    @Column(columnDefinition = "TEXT")
    private String customMissedTemplate;

    @Column(columnDefinition = "TEXT")
    private String customUpcomingTemplate;

    @Column(columnDefinition = "TEXT")
    private String customCompletedTemplate;

    @Column(columnDefinition = "TEXT")
    private String customLateTemplate;

    private boolean active = true;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public Activity() {}

    public static ActivityBuilder builder() {
        return new ActivityBuilder();
    }

    public static class ActivityBuilder {
        private Long id;
        private User user;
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

        public ActivityBuilder id(Long id) { this.id = id; return this; }
        public ActivityBuilder user(User user) { this.user = user; return this; }
        public ActivityBuilder title(String title) { this.title = title; return this; }
        public ActivityBuilder description(String description) { this.description = description; return this; }
        public ActivityBuilder category(String category) { this.category = category; return this; }
        public ActivityBuilder priority(Priority priority) { this.priority = priority; return this; }
        public ActivityBuilder scheduleType(ScheduleType scheduleType) { this.scheduleType = scheduleType; return this; }
        public ActivityBuilder daysOfWeek(String daysOfWeek) { this.daysOfWeek = daysOfWeek; return this; }
        public ActivityBuilder startTime(LocalTime startTime) { this.startTime = startTime; return this; }
        public ActivityBuilder endTime(LocalTime endTime) { this.endTime = endTime; return this; }
        public ActivityBuilder startDate(LocalDate startDate) { this.startDate = startDate; return this; }
        public ActivityBuilder endDate(LocalDate endDate) { this.endDate = endDate; return this; }
        public ActivityBuilder emailAlert(boolean emailAlert) { this.emailAlert = emailAlert; return this; }
        public ActivityBuilder smsAlert(boolean smsAlert) { this.smsAlert = smsAlert; return this; }
        public ActivityBuilder whatsappAlert(boolean whatsappAlert) { this.whatsappAlert = whatsappAlert; return this; }
        public ActivityBuilder notifyOnMissed(boolean notifyOnMissed) { this.notifyOnMissed = notifyOnMissed; return this; }
        public ActivityBuilder notifyOnUpcoming(boolean notifyOnUpcoming) { this.notifyOnUpcoming = notifyOnUpcoming; return this; }
        public ActivityBuilder notifyOnCompletion(boolean notifyOnCompletion) { this.notifyOnCompletion = notifyOnCompletion; return this; }
        public ActivityBuilder notifyOnLateCompletion(boolean notifyOnLateCompletion) { this.notifyOnLateCompletion = notifyOnLateCompletion; return this; }
        public ActivityBuilder reminderMinutesBefore(int reminderMinutesBefore) { this.reminderMinutesBefore = reminderMinutesBefore; return this; }
        public ActivityBuilder alarmEnabled(boolean alarmEnabled) { this.alarmEnabled = alarmEnabled; return this; }
        public ActivityBuilder alarmMinutesBefore(int alarmMinutesBefore) { this.alarmMinutesBefore = alarmMinutesBefore; return this; }
        public ActivityBuilder alarmSound(String alarmSound) { this.alarmSound = alarmSound; return this; }
        public ActivityBuilder alarmSnoozeMinutes(Integer alarmSnoozeMinutes) { this.alarmSnoozeMinutes = alarmSnoozeMinutes; return this; }
        public ActivityBuilder alarmVibrationEnabled(Boolean alarmVibrationEnabled) { this.alarmVibrationEnabled = alarmVibrationEnabled; return this; }
        public ActivityBuilder emailRecipientType(String emailRecipientType) { this.emailRecipientType = emailRecipientType; return this; }
        public ActivityBuilder customRecipientEmail(String customRecipientEmail) { this.customRecipientEmail = customRecipientEmail; return this; }
        public ActivityBuilder customRecipientPhone(String customRecipientPhone) { this.customRecipientPhone = customRecipientPhone; return this; }
        public ActivityBuilder smsRecipientType(String smsRecipientType) { this.smsRecipientType = smsRecipientType; return this; }
        public ActivityBuilder customSmsNumber(String customSmsNumber) { this.customSmsNumber = customSmsNumber; return this; }
        public ActivityBuilder whatsappRecipientType(String whatsappRecipientType) { this.whatsappRecipientType = whatsappRecipientType; return this; }
        public ActivityBuilder customWhatsappNumber(String customWhatsappNumber) { this.customWhatsappNumber = customWhatsappNumber; return this; }
        public ActivityBuilder customMissedTemplate(String customMissedTemplate) { this.customMissedTemplate = customMissedTemplate; return this; }
        public ActivityBuilder customUpcomingTemplate(String customUpcomingTemplate) { this.customUpcomingTemplate = customUpcomingTemplate; return this; }
        public ActivityBuilder customCompletedTemplate(String customCompletedTemplate) { this.customCompletedTemplate = customCompletedTemplate; return this; }
        public ActivityBuilder customLateTemplate(String customLateTemplate) { this.customLateTemplate = customLateTemplate; return this; }
        public ActivityBuilder active(boolean active) { this.active = active; return this; }

        public Activity build() {
            Activity a = new Activity();
            a.id = this.id;
            a.user = this.user;
            a.title = this.title;
            a.description = this.description;
            a.category = this.category;
            a.priority = this.priority;
            a.scheduleType = this.scheduleType;
            a.daysOfWeek = this.daysOfWeek;
            a.startTime = this.startTime;
            a.endTime = this.endTime;
            a.startDate = this.startDate;
            a.endDate = this.endDate;
            a.emailAlert = this.emailAlert;
            a.smsAlert = this.smsAlert;
            a.whatsappAlert = this.whatsappAlert;
            a.notifyOnMissed = this.notifyOnMissed;
            a.notifyOnUpcoming = this.notifyOnUpcoming;
            a.notifyOnCompletion = this.notifyOnCompletion;
            a.notifyOnLateCompletion = this.notifyOnLateCompletion;
            a.reminderMinutesBefore = this.reminderMinutesBefore;
            a.alarmEnabled = this.alarmEnabled;
            a.alarmMinutesBefore = this.alarmMinutesBefore;
            a.alarmSound = this.alarmSound != null ? this.alarmSound : "gentle_chime";
            a.alarmSnoozeMinutes = (this.alarmSnoozeMinutes != null && this.alarmSnoozeMinutes > 0) ? this.alarmSnoozeMinutes : 5;
            a.alarmVibrationEnabled = this.alarmVibrationEnabled != null ? this.alarmVibrationEnabled : true;
            a.emailRecipientType = this.emailRecipientType != null ? this.emailRecipientType : "COMMON";
            a.customRecipientEmail = this.customRecipientEmail;
            a.customRecipientPhone = this.customRecipientPhone;
            a.smsRecipientType = this.smsRecipientType != null ? this.smsRecipientType : "COMMON";
            a.customSmsNumber = this.customSmsNumber;
            a.whatsappRecipientType = this.whatsappRecipientType != null ? this.whatsappRecipientType : "COMMON";
            a.customWhatsappNumber = this.customWhatsappNumber;
            a.customMissedTemplate = this.customMissedTemplate;
            a.customUpcomingTemplate = this.customUpcomingTemplate;
            a.customCompletedTemplate = this.customCompletedTemplate;
            a.customLateTemplate = this.customLateTemplate;
            a.active = this.active;
            return a;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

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

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
