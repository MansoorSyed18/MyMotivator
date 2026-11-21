package com.lifegrid.controller;

import com.lifegrid.dto.TaskOccurrenceDto;
import com.lifegrid.model.User;
import com.lifegrid.model.enums.TaskStatus;
import com.lifegrid.service.TaskTrackingService;
import com.lifegrid.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
public class TaskOccurrenceController {

    private final TaskTrackingService taskTrackingService;
    private final UserService userService;

    public TaskOccurrenceController(TaskTrackingService taskTrackingService, UserService userService) {
        this.taskTrackingService = taskTrackingService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<TaskOccurrenceDto>> getTasksForDate(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        User user = userService.getCurrentAuthenticatedUser();
        if (date == null) {
            date = LocalDate.now();
        }
        return ResponseEntity.ok(taskTrackingService.getTasksForDate(user, date));
    }

    @GetMapping("/upcoming")
    public ResponseEntity<List<TaskOccurrenceDto>> getUpcomingTasks(
            @RequestParam(required = false, defaultValue = "7") int days) {
        User user = userService.getCurrentAuthenticatedUser();
        return ResponseEntity.ok(taskTrackingService.getUpcomingTasks(user, days));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskOccurrenceDto> updateTaskStatus(
            @PathVariable Long id,
            @RequestParam TaskStatus status) {
        User user = userService.getCurrentAuthenticatedUser();
        return ResponseEntity.ok(taskTrackingService.markTaskStatus(id, status, user));
    }

    @PatchMapping("/{id}/notes")
    public ResponseEntity<TaskOccurrenceDto> updateTaskNotes(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        User user = userService.getCurrentAuthenticatedUser();
        String notes = body.getOrDefault("notes", "");
        return ResponseEntity.ok(taskTrackingService.updateTaskNotes(id, notes, user));
    }
}
