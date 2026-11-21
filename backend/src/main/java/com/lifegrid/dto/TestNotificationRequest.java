package com.lifegrid.dto;

public class TestNotificationRequest {

    private String emailRecipientType = "COMMON"; // COMMON or CUSTOM
    private String customEmail;
    private String email;
    private String message;

    public TestNotificationRequest() {}

    public TestNotificationRequest(String email, String message) {
        this.email = email;
        this.message = message;
    }

    public String getEmailRecipientType() {
        return emailRecipientType != null ? emailRecipientType : "COMMON";
    }

    public void setEmailRecipientType(String emailRecipientType) {
        this.emailRecipientType = emailRecipientType;
    }

    public String getCustomEmail() {
        return customEmail;
    }

    public void setCustomEmail(String customEmail) {
        this.customEmail = customEmail;
    }

    public String getEmail() {
        return email != null ? email : customEmail;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
