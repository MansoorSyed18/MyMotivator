package com.lifegrid.dto;

public class AuthResponse {
    private String token;
    private String type = "Bearer";
    private Long id;
    private String username;
    private String email;
    private String notificationEmail;
    private String phoneNumber;
    private String smsPhoneNumber;
    private String whatsappPhoneNumber;

    public AuthResponse() {}

    public AuthResponse(String token, String type, Long id, String username, String email, String phoneNumber, String smsPhoneNumber, String whatsappPhoneNumber) {
        this.token = token;
        this.type = type != null ? type : "Bearer";
        this.id = id;
        this.username = username;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.smsPhoneNumber = smsPhoneNumber;
        this.whatsappPhoneNumber = whatsappPhoneNumber;
    }

    public static AuthResponseBuilder builder() {
        return new AuthResponseBuilder();
    }

    public static class AuthResponseBuilder {
        private String token;
        private String type = "Bearer";
        private Long id;
        private String username;
        private String email;
        private String notificationEmail;
        private String phoneNumber;
        private String smsPhoneNumber;
        private String whatsappPhoneNumber;

        public AuthResponseBuilder token(String token) { this.token = token; return this; }
        public AuthResponseBuilder type(String type) { this.type = type; return this; }
        public AuthResponseBuilder id(Long id) { this.id = id; return this; }
        public AuthResponseBuilder username(String username) { this.username = username; return this; }
        public AuthResponseBuilder email(String email) { this.email = email; return this; }
        public AuthResponseBuilder notificationEmail(String notificationEmail) { this.notificationEmail = notificationEmail; return this; }
        public AuthResponseBuilder phoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; return this; }
        public AuthResponseBuilder smsPhoneNumber(String smsPhoneNumber) { this.smsPhoneNumber = smsPhoneNumber; return this; }
        public AuthResponseBuilder whatsappPhoneNumber(String whatsappPhoneNumber) { this.whatsappPhoneNumber = whatsappPhoneNumber; return this; }

        public AuthResponse build() {
            AuthResponse r = new AuthResponse(token, type, id, username, email, phoneNumber, smsPhoneNumber, whatsappPhoneNumber);
            r.setNotificationEmail(this.notificationEmail);
            return r;
        }
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNotificationEmail() { return notificationEmail; }
    public void setNotificationEmail(String notificationEmail) { this.notificationEmail = notificationEmail; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getSmsPhoneNumber() { return smsPhoneNumber; }
    public void setSmsPhoneNumber(String smsPhoneNumber) { this.smsPhoneNumber = smsPhoneNumber; }

    public String getWhatsappPhoneNumber() { return whatsappPhoneNumber; }
    public void setWhatsappPhoneNumber(String whatsappPhoneNumber) { this.whatsappPhoneNumber = whatsappPhoneNumber; }
}
