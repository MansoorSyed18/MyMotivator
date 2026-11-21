package com.lifegrid.dto;

import java.time.LocalDateTime;

public class TestNotificationResponse {

    private LocalDateTime timestamp;
    private ChannelResult email;

    public TestNotificationResponse() {
        this.timestamp = LocalDateTime.now();
    }

    public TestNotificationResponse(LocalDateTime timestamp, ChannelResult email) {
        this.timestamp = timestamp;
        this.email = email;
    }

    public TestNotificationResponse(LocalDateTime timestamp, ChannelResult email, ChannelResult sms, ChannelResult whatsapp) {
        this.timestamp = timestamp;
        this.email = email;
    }

    public static class ChannelResult {
        private String status; // SENT_TO_PROVIDER, FAILED, NOT_CONFIGURED
        private String recipient;
        private String details;
        private String error;
        private String providerMessageSid;

        public ChannelResult() {}

        public ChannelResult(String status, String recipient, String details, String error) {
            this(status, recipient, details, error, null);
        }

        public ChannelResult(String status, String recipient, String details, String error, String providerMessageSid) {
            this.status = status;
            this.recipient = recipient;
            this.details = details;
            this.error = error;
            this.providerMessageSid = providerMessageSid;
        }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public String getRecipient() { return recipient; }
        public void setRecipient(String recipient) { this.recipient = recipient; }

        public String getDetails() { return details; }
        public void setDetails(String details) { this.details = details; }

        public String getError() { return error; }
        public void setError(String error) { this.error = error; }

        public String getProviderMessageSid() { return providerMessageSid; }
        public void setProviderMessageSid(String providerMessageSid) { this.providerMessageSid = providerMessageSid; }
    }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public ChannelResult getEmail() { return email; }
    public void setEmail(ChannelResult email) { this.email = email; }

    @Deprecated
    public ChannelResult getSms() { return null; }

    @Deprecated
    public ChannelResult getWhatsapp() { return null; }
}
