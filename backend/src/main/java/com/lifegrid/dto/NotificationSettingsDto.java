package com.lifegrid.dto;

public class NotificationSettingsDto {

    private String commonEmail;
    private String accountEmail;
    private boolean emailNotificationsEnabled = true;

    public NotificationSettingsDto() {}

    public NotificationSettingsDto(String commonEmail, String accountEmail, boolean emailNotificationsEnabled) {
        this.commonEmail = commonEmail;
        this.accountEmail = accountEmail;
        this.emailNotificationsEnabled = emailNotificationsEnabled;
    }

    public String getCommonEmail() {
        return commonEmail;
    }

    public void setCommonEmail(String commonEmail) {
        this.commonEmail = commonEmail;
    }

    public String getAccountEmail() {
        return accountEmail;
    }

    public void setAccountEmail(String accountEmail) {
        this.accountEmail = accountEmail;
    }

    public boolean isEmailNotificationsEnabled() {
        return emailNotificationsEnabled;
    }

    public void setEmailNotificationsEnabled(boolean emailNotificationsEnabled) {
        this.emailNotificationsEnabled = emailNotificationsEnabled;
    }
}
