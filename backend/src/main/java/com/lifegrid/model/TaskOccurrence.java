package com.lifegrid.model;

import com.lifegrid.model.enums.NotificationChannel;
import com.lifegrid.model.enums.NotificationEventType;
import com.lifegrid.model.enums.TaskStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "task_occurrences", indexes = {
        @Index(name = "idx_user_date", columnList = "user_id, occurrenceDate"),
        @Index(name = "idx_status", columnList = "status")
})
public class TaskOccurrence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "activity_id", nullable = false)
    private Activity activity;

    @Column(nullable = false)
    private LocalDate occurrenceDate;

    @Column(nullable = false)
    private LocalTime scheduledStartTime;

    @Column(nullable = false)
    private LocalTime scheduledEndTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskStatus status = TaskStatus.PENDING;

    private LocalDateTime completedAt;

    private boolean missedAlertSent = false;
    private boolean reminderAlertSent = false;
    private boolean completionAlertSent = false;
    private boolean lateCompletionAlertSent = false;

    // Independent channel idempotency tracking
    private boolean missedEmailSent = false;
    private boolean missedSmsSent = false;
    private boolean missedWhatsappSent = false;

    private boolean reminderEmailSent = false;
    private boolean reminderSmsSent = false;
    private boolean reminderWhatsappSent = false;

    private boolean completionEmailSent = false;
    private boolean completionSmsSent = false;
    private boolean completionWhatsappSent = false;

    private boolean lateCompletionEmailSent = false;
    private boolean lateCompletionSmsSent = false;
    private boolean lateCompletionWhatsappSent = false;

    @Column(length = 500)
    private String notes;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public TaskOccurrence() {}

    public static TaskOccurrenceBuilder builder() {
        return new TaskOccurrenceBuilder();
    }

    public static class TaskOccurrenceBuilder {
        private Long id;
        private User user;
        private Activity activity;
        private LocalDate occurrenceDate;
        private LocalTime scheduledStartTime;
        private LocalTime scheduledEndTime;
        private TaskStatus status = TaskStatus.PENDING;
        private LocalDateTime completedAt;
        private boolean missedAlertSent = false;
        private boolean reminderAlertSent = false;
        private boolean completionAlertSent = false;
        private boolean lateCompletionAlertSent = false;
        private String notes;

        public TaskOccurrenceBuilder id(Long id) { this.id = id; return this; }
        public TaskOccurrenceBuilder user(User user) { this.user = user; return this; }
        public TaskOccurrenceBuilder activity(Activity activity) { this.activity = activity; return this; }
        public TaskOccurrenceBuilder occurrenceDate(LocalDate occurrenceDate) { this.occurrenceDate = occurrenceDate; return this; }
        public TaskOccurrenceBuilder scheduledStartTime(LocalTime scheduledStartTime) { this.scheduledStartTime = scheduledStartTime; return this; }
        public TaskOccurrenceBuilder scheduledEndTime(LocalTime scheduledEndTime) { this.scheduledEndTime = scheduledEndTime; return this; }
        public TaskOccurrenceBuilder status(TaskStatus status) { this.status = status; return this; }
        public TaskOccurrenceBuilder completedAt(LocalDateTime completedAt) { this.completedAt = completedAt; return this; }
        public TaskOccurrenceBuilder missedAlertSent(boolean missedAlertSent) { this.missedAlertSent = missedAlertSent; return this; }
        public TaskOccurrenceBuilder reminderAlertSent(boolean reminderAlertSent) { this.reminderAlertSent = reminderAlertSent; return this; }
        public TaskOccurrenceBuilder completionAlertSent(boolean completionAlertSent) { this.completionAlertSent = completionAlertSent; return this; }
        public TaskOccurrenceBuilder lateCompletionAlertSent(boolean lateCompletionAlertSent) { this.lateCompletionAlertSent = lateCompletionAlertSent; return this; }
        public TaskOccurrenceBuilder notes(String notes) { this.notes = notes; return this; }

        public TaskOccurrence build() {
            TaskOccurrence t = new TaskOccurrence();
            t.id = this.id;
            t.user = this.user;
            t.activity = this.activity;
            t.occurrenceDate = this.occurrenceDate;
            t.scheduledStartTime = this.scheduledStartTime;
            t.scheduledEndTime = this.scheduledEndTime;
            t.status = this.status;
            t.completedAt = this.completedAt;
            t.missedAlertSent = this.missedAlertSent;
            t.reminderAlertSent = this.reminderAlertSent;
            t.completionAlertSent = this.completionAlertSent;
            t.lateCompletionAlertSent = this.lateCompletionAlertSent;
            t.notes = this.notes;
            return t;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Activity getActivity() { return activity; }
    public void setActivity(Activity activity) { this.activity = activity; }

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

    public boolean isMissedAlertSent() { return missedAlertSent; }
    public void setMissedAlertSent(boolean missedAlertSent) { this.missedAlertSent = missedAlertSent; }

    public boolean isReminderAlertSent() { return reminderAlertSent; }
    public void setReminderAlertSent(boolean reminderAlertSent) { this.reminderAlertSent = reminderAlertSent; }

    public boolean isCompletionAlertSent() { return completionAlertSent; }
    public void setCompletionAlertSent(boolean completionAlertSent) { this.completionAlertSent = completionAlertSent; }

    public boolean isLateCompletionAlertSent() { return lateCompletionAlertSent; }
    public void setLateCompletionAlertSent(boolean lateCompletionAlertSent) { this.lateCompletionAlertSent = lateCompletionAlertSent; }

    public boolean isChannelAlertSent(NotificationEventType eventType, NotificationChannel channel) {
        if (eventType == null || channel == null) return false;
        return switch (eventType) {
            case UPCOMING_REMINDER -> switch (channel) {
                case EMAIL -> reminderEmailSent;
                case SMS -> reminderSmsSent;
                case WHATSAPP -> reminderWhatsappSent;
            };
            case TASK_MISSED -> switch (channel) {
                case EMAIL -> missedEmailSent;
                case SMS -> missedSmsSent;
                case WHATSAPP -> missedWhatsappSent;
            };
            case TASK_COMPLETED -> switch (channel) {
                case EMAIL -> completionEmailSent;
                case SMS -> completionSmsSent;
                case WHATSAPP -> completionWhatsappSent;
            };
            case LATE_COMPLETED -> switch (channel) {
                case EMAIL -> lateCompletionEmailSent;
                case SMS -> lateCompletionSmsSent;
                case WHATSAPP -> lateCompletionWhatsappSent;
            };
            case TEST -> false;
        };
    }

    public void markChannelAlertSent(NotificationEventType eventType, NotificationChannel channel) {
        if (eventType == null || channel == null) return;
        switch (eventType) {
            case UPCOMING_REMINDER -> {
                switch (channel) {
                    case EMAIL -> reminderEmailSent = true;
                    case SMS -> reminderSmsSent = true;
                    case WHATSAPP -> reminderWhatsappSent = true;
                }
                reminderAlertSent = true;
            }
            case TASK_MISSED -> {
                switch (channel) {
                    case EMAIL -> missedEmailSent = true;
                    case SMS -> missedSmsSent = true;
                    case WHATSAPP -> missedWhatsappSent = true;
                }
                missedAlertSent = true;
            }
            case TASK_COMPLETED -> {
                switch (channel) {
                    case EMAIL -> completionEmailSent = true;
                    case SMS -> completionSmsSent = true;
                    case WHATSAPP -> completionWhatsappSent = true;
                }
                completionAlertSent = true;
            }
            case LATE_COMPLETED -> {
                switch (channel) {
                    case EMAIL -> lateCompletionEmailSent = true;
                    case SMS -> lateCompletionSmsSent = true;
                    case WHATSAPP -> lateCompletionWhatsappSent = true;
                }
                lateCompletionAlertSent = true;
            }
            case TEST -> {}
        }
    }

    public boolean isMissedEmailSent() { return missedEmailSent; }
    public void setMissedEmailSent(boolean missedEmailSent) { this.missedEmailSent = missedEmailSent; }

    public boolean isMissedSmsSent() { return missedSmsSent; }
    public void setMissedSmsSent(boolean missedSmsSent) { this.missedSmsSent = missedSmsSent; }

    public boolean isMissedWhatsappSent() { return missedWhatsappSent; }
    public void setMissedWhatsappSent(boolean missedWhatsappSent) { this.missedWhatsappSent = missedWhatsappSent; }

    public boolean isReminderEmailSent() { return reminderEmailSent; }
    public void setReminderEmailSent(boolean reminderEmailSent) { this.reminderEmailSent = reminderEmailSent; }

    public boolean isReminderSmsSent() { return reminderSmsSent; }
    public void setReminderSmsSent(boolean reminderSmsSent) { this.reminderSmsSent = reminderSmsSent; }

    public boolean isReminderWhatsappSent() { return reminderWhatsappSent; }
    public void setReminderWhatsappSent(boolean reminderWhatsappSent) { this.reminderWhatsappSent = reminderWhatsappSent; }

    public boolean isCompletionEmailSent() { return completionEmailSent; }
    public void setCompletionEmailSent(boolean completionEmailSent) { this.completionEmailSent = completionEmailSent; }

    public boolean isCompletionSmsSent() { return completionSmsSent; }
    public void setCompletionSmsSent(boolean completionSmsSent) { this.completionSmsSent = completionSmsSent; }

    public boolean isCompletionWhatsappSent() { return completionWhatsappSent; }
    public void setCompletionWhatsappSent(boolean completionWhatsappSent) { this.completionWhatsappSent = completionWhatsappSent; }

    public boolean isLateCompletionEmailSent() { return lateCompletionEmailSent; }
    public void setLateCompletionEmailSent(boolean lateCompletionEmailSent) { this.lateCompletionEmailSent = lateCompletionEmailSent; }

    public boolean isLateCompletionSmsSent() { return lateCompletionSmsSent; }
    public void setLateCompletionSmsSent(boolean lateCompletionSmsSent) { this.lateCompletionSmsSent = lateCompletionSmsSent; }

    public boolean isLateCompletionWhatsappSent() { return lateCompletionWhatsappSent; }
    public void setLateCompletionWhatsappSent(boolean lateCompletionWhatsappSent) { this.lateCompletionWhatsappSent = lateCompletionWhatsappSent; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
