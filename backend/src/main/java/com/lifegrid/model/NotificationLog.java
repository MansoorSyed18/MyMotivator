package com.lifegrid.model;

import com.lifegrid.model.enums.NotificationChannel;
import com.lifegrid.model.enums.NotificationEventType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "notification_logs")
public class NotificationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_occurrence_id")
    @JsonIgnore
    private TaskOccurrence taskOccurrence;

    @Column(length = 150)
    private String taskName;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private NotificationEventType eventType = NotificationEventType.TASK_MISSED;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NotificationChannel channel;

    @Column(nullable = false, length = 150)
    private String recipient;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(nullable = false, length = 30)
    private String status; // SENT_TO_PROVIDER, DELIVERED, FAILED, NOT_CONFIGURED

    @Column(length = 500)
    private String failureReason;

    @Column(length = 30)
    private String deliveryStatus;

    @Column(length = 64)
    private String providerMessageSid;

    @Column(length = 20)
    private String recipientType; // COMMON or CUSTOM

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime sentAt;

    public NotificationLog() {}

    public static NotificationLogBuilder builder() {
        return new NotificationLogBuilder();
    }

    public static class NotificationLogBuilder {
        private Long id;
        private User user;
        private TaskOccurrence taskOccurrence;
        private String taskName;
        private NotificationEventType eventType = NotificationEventType.TASK_MISSED;
        private NotificationChannel channel;
        private String recipient;
        private String title;
        private String message;
        private String status;
        private String failureReason;
        private String deliveryStatus;
        private String providerMessageSid;
        private String recipientType;

        public NotificationLogBuilder id(Long id) { this.id = id; return this; }
        public NotificationLogBuilder user(User user) { this.user = user; return this; }
        public NotificationLogBuilder taskOccurrence(TaskOccurrence taskOccurrence) { this.taskOccurrence = taskOccurrence; return this; }
        public NotificationLogBuilder taskName(String taskName) { this.taskName = taskName; return this; }
        public NotificationLogBuilder eventType(NotificationEventType eventType) { this.eventType = eventType; return this; }
        public NotificationLogBuilder channel(NotificationChannel channel) { this.channel = channel; return this; }
        public NotificationLogBuilder recipient(String recipient) { this.recipient = recipient; return this; }
        public NotificationLogBuilder title(String title) { this.title = title; return this; }
        public NotificationLogBuilder message(String message) { this.message = message; return this; }
        public NotificationLogBuilder status(String status) { this.status = status; return this; }
        public NotificationLogBuilder failureReason(String failureReason) { this.failureReason = failureReason; return this; }
        public NotificationLogBuilder deliveryStatus(String deliveryStatus) { this.deliveryStatus = deliveryStatus; return this; }
        public NotificationLogBuilder providerMessageSid(String providerMessageSid) { this.providerMessageSid = providerMessageSid; return this; }
        public NotificationLogBuilder recipientType(String recipientType) { this.recipientType = recipientType; return this; }

        public NotificationLog build() {
            NotificationLog n = new NotificationLog();
            n.id = this.id;
            n.user = this.user;
            n.taskOccurrence = this.taskOccurrence;
            n.taskName = this.taskName;
            n.eventType = this.eventType;
            n.channel = this.channel;
            n.recipient = this.recipient;
            n.title = this.title;
            n.message = this.message;
            n.status = this.status;
            n.failureReason = this.failureReason;
            n.deliveryStatus = this.deliveryStatus != null ? this.deliveryStatus : this.status;
            n.providerMessageSid = this.providerMessageSid;
            n.recipientType = this.recipientType;
            return n;
        }
    }

    public String getMaskedRecipient() {
        if (recipient == null || recipient.isBlank()) return "N/A";
        if (recipient.contains("@")) {
            String[] parts = recipient.split("@", 2);
            String name = parts[0];
            String domain = parts.length > 1 ? parts[1] : "";
            if (name.length() <= 2) {
                return name.charAt(0) + "***@" + domain;
            }
            return name.charAt(0) + "***" + name.charAt(name.length() - 1) + "@" + domain;
        } else {
            if (recipient.length() > 6) {
                return recipient.substring(0, 3) + "*****" + recipient.substring(recipient.length() - 4);
            }
            return "***" + recipient.substring(Math.max(0, recipient.length() - 2));
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public TaskOccurrence getTaskOccurrence() { return taskOccurrence; }
    public void setTaskOccurrence(TaskOccurrence taskOccurrence) { this.taskOccurrence = taskOccurrence; }

    public String getTaskName() { return taskName; }
    public void setTaskName(String taskName) { this.taskName = taskName; }

    public NotificationEventType getEventType() { return eventType; }
    public void setEventType(NotificationEventType eventType) { this.eventType = eventType; }

    public NotificationChannel getChannel() { return channel; }
    public void setChannel(NotificationChannel channel) { this.channel = channel; }

    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }

    public String getDeliveryStatus() { return deliveryStatus; }
    public void setDeliveryStatus(String deliveryStatus) { this.deliveryStatus = deliveryStatus; }

    public String getProviderMessageSid() { return providerMessageSid; }
    public void setProviderMessageSid(String providerMessageSid) { this.providerMessageSid = providerMessageSid; }

    public String getRecipientType() { return recipientType; }
    public void setRecipientType(String recipientType) { this.recipientType = recipientType; }

    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }
}
