package com.lifegrid.controller;

import com.lifegrid.dto.DashboardSummaryDto;
import com.lifegrid.model.User;
import com.lifegrid.service.AnalyticsService;
import com.lifegrid.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final AnalyticsService analyticsService;
    private final UserService userService;

    public DashboardController(AnalyticsService analyticsService, UserService userService) {
        this.analyticsService = analyticsService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<DashboardSummaryDto> getDashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        User user = userService.getCurrentAuthenticatedUser();
        return ResponseEntity.ok(analyticsService.getDashboardSummary(user, date));
    }
}
