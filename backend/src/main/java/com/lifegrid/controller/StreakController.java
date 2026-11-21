package com.lifegrid.controller;

import com.lifegrid.dto.StreakDto;
import com.lifegrid.model.User;
import com.lifegrid.service.StreakService;
import com.lifegrid.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping({"/api/streaks", "/api/analytics/streaks"})
public class StreakController {

    private final StreakService streakService;
    private final UserService userService;

    public StreakController(StreakService streakService, UserService userService) {
        this.streakService = streakService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<StreakDto> getStreaks(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        User user = userService.getCurrentAuthenticatedUser();
        if (date != null) {
            return ResponseEntity.ok(streakService.calculateStreaks(user, date));
        }
        return ResponseEntity.ok(streakService.getStreakDetails(user));
    }
}
