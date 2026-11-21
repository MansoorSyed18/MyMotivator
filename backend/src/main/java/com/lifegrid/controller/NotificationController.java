package com.lifegrid.controller;

import com.lifegrid.dto.NotificationSettingsDto;
import com.lifegrid.dto.TestNotificationRequest;
import com.lifegrid.dto.TestNotificationResponse;
import com.lifegrid.model.NotificationLog;
import com.lifegrid.model.User;
import com.lifegrid.service.NotificationService;
import com.lifegrid.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserService userService;

    public NotificationController(NotificationService notificationService, UserService userService) {
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<NotificationLog>> getNotificationHistory() {
        User user = userService.getCurrentAuthenticatedUser();
        return ResponseEntity.ok(notificationService.getUserNotificationLogs(user));
    }

    @GetMapping("/settings")
    public ResponseEntity<NotificationSettingsDto> getNotificationSettings() {
        User user = userService.getCurrentAuthenticatedUser();
        return ResponseEntity.ok(new NotificationSettingsDto(
                user.getNotificationEmail(),
                user.getEmail(),
                notificationService.isEmailNotificationsEnabled()
        ));
    }

    @PutMapping("/settings")
    public ResponseEntity<NotificationSettingsDto> updateNotificationSettings(@RequestBody NotificationSettingsDto dto) {
        User user = userService.getCurrentAuthenticatedUser();
        User updated = userService.updateNotificationEmail(user, dto.getCommonEmail());
        return ResponseEntity.ok(new NotificationSettingsDto(
                updated.getNotificationEmail(),
                updated.getEmail(),
                notificationService.isEmailNotificationsEnabled()
        ));
    }

    /**
     * DEVELOPMENT_TEST_NOTIFICATION endpoint
     * Restricted to authenticated users. Triggers immediate test email dispatch
     * through Gmail SMTP, returning provider acceptance status (SENT_TO_PROVIDER or FAILED).
     */
    @PostMapping("/test")
    public ResponseEntity<TestNotificationResponse> sendTestNotification(
            @RequestBody(required = false) TestNotificationRequest request) {
        User user = userService.getCurrentAuthenticatedUser();
        if (request == null) {
            request = new TestNotificationRequest();
        }
        TestNotificationResponse response = notificationService.sendTestNotification(user, request);
        return ResponseEntity.ok(response);
    }
}
