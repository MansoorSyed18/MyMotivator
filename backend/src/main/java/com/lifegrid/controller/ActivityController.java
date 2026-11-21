package com.lifegrid.controller;

import com.lifegrid.dto.ActivityDto;
import com.lifegrid.dto.BulkDeleteRequestDto;
import com.lifegrid.dto.BulkDeleteResponseDto;
import com.lifegrid.model.User;
import com.lifegrid.service.ActivityService;
import com.lifegrid.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/activities")
public class ActivityController {

    private final ActivityService activityService;
    private final UserService userService;

    public ActivityController(ActivityService activityService, UserService userService) {
        this.activityService = activityService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<ActivityDto>> getActivities() {
        User user = userService.getCurrentAuthenticatedUser();
        return ResponseEntity.ok(activityService.getUserActivities(user));
    }

    @PostMapping
    public ResponseEntity<ActivityDto> createActivity(@Valid @RequestBody ActivityDto dto) {
        User user = userService.getCurrentAuthenticatedUser();
        return ResponseEntity.ok(activityService.createActivity(dto, user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ActivityDto> getActivity(@PathVariable Long id) {
        User user = userService.getCurrentAuthenticatedUser();
        return ResponseEntity.ok(activityService.getActivityById(id, user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ActivityDto> updateActivity(@PathVariable Long id, @Valid @RequestBody ActivityDto dto) {
        User user = userService.getCurrentAuthenticatedUser();
        return ResponseEntity.ok(activityService.updateActivity(id, dto, user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteActivity(@PathVariable Long id) {
        User user = userService.getCurrentAuthenticatedUser();
        activityService.deleteActivity(id, user);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/bulk-delete")
    public ResponseEntity<BulkDeleteResponseDto> bulkDeleteActivities(@RequestBody BulkDeleteRequestDto request) {
        User user = userService.getCurrentAuthenticatedUser();
        return ResponseEntity.ok(activityService.deleteActivities(request.getIds(), user));
    }

    @DeleteMapping("/bulk")
    public ResponseEntity<BulkDeleteResponseDto> bulkDeleteActivitiesDeleteMethod(@RequestBody BulkDeleteRequestDto request) {
        User user = userService.getCurrentAuthenticatedUser();
        return ResponseEntity.ok(activityService.deleteActivities(request.getIds(), user));
    }
}
