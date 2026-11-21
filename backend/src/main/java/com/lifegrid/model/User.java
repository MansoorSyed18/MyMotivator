package com.lifegrid.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(length = 100)
    private String notificationEmail; // Account-level common notification email address

    @Column(nullable = false)
    private String password;

    @Column(length = 25)
    private String phoneNumber;

    @Column(length = 25)
    private String smsPhoneNumber; // Common SMS mobile number (E.164)

    @Column(length = 25)
    private String whatsappPhoneNumber; // Common WhatsApp mobile number (E.164)

    @Column(nullable = false)
    private String role = "ROLE_USER";

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public User() {}

    public User(Long id, String username, String email, String password, String phoneNumber, String role) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.phoneNumber = phoneNumber;
        this.smsPhoneNumber = phoneNumber;
        this.whatsappPhoneNumber = phoneNumber;
        this.role = role != null ? role : "ROLE_USER";
    }

    public static UserBuilder builder() {
        return new UserBuilder();
    }

    public static class UserBuilder {
        private Long id;
        private String username;
        private String email;
        private String notificationEmail;
        private String password;
        private String phoneNumber;
        private String smsPhoneNumber;
        private String whatsappPhoneNumber;
        private String role = "ROLE_USER";

        public UserBuilder id(Long id) { this.id = id; return this; }
        public UserBuilder username(String username) { this.username = username; return this; }
        public UserBuilder email(String email) { this.email = email; return this; }
        public UserBuilder notificationEmail(String notificationEmail) { this.notificationEmail = notificationEmail; return this; }
        public UserBuilder password(String password) { this.password = password; return this; }
        public UserBuilder phoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; return this; }
        public UserBuilder smsPhoneNumber(String smsPhoneNumber) { this.smsPhoneNumber = smsPhoneNumber; return this; }
        public UserBuilder whatsappPhoneNumber(String whatsappPhoneNumber) { this.whatsappPhoneNumber = whatsappPhoneNumber; return this; }
        public UserBuilder role(String role) { this.role = role; return this; }

        public User build() {
            User u = new User(id, username, email, password, phoneNumber, role);
            if (this.notificationEmail != null) u.setNotificationEmail(this.notificationEmail);
            if (this.smsPhoneNumber != null) u.setSmsPhoneNumber(this.smsPhoneNumber);
            if (this.whatsappPhoneNumber != null) u.setWhatsappPhoneNumber(this.whatsappPhoneNumber);
            return u;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNotificationEmail() { return notificationEmail; }
    public void setNotificationEmail(String notificationEmail) { this.notificationEmail = notificationEmail; }

    /**
     * Resolves the effective common notification email.
     * Returns notificationEmail if configured; otherwise defaults to account login email.
     */
    public String getEffectiveNotificationEmail() {
        return (notificationEmail != null && !notificationEmail.isBlank())
                ? notificationEmail.trim()
                : (email != null ? email.trim() : null);
    }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        if (this.smsPhoneNumber == null) this.smsPhoneNumber = phoneNumber;
        if (this.whatsappPhoneNumber == null) this.whatsappPhoneNumber = phoneNumber;
    }

    public String getSmsPhoneNumber() {
        return (smsPhoneNumber != null && !smsPhoneNumber.isBlank()) ? smsPhoneNumber : phoneNumber;
    }

    public void setSmsPhoneNumber(String smsPhoneNumber) {
        this.smsPhoneNumber = smsPhoneNumber;
    }

    public String getWhatsappPhoneNumber() {
        return (whatsappPhoneNumber != null && !whatsappPhoneNumber.isBlank()) ? whatsappPhoneNumber : phoneNumber;
    }

    public void setWhatsappPhoneNumber(String whatsappPhoneNumber) {
        this.whatsappPhoneNumber = whatsappPhoneNumber;
    }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
