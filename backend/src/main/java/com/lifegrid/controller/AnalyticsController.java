package com.lifegrid.controller;

import com.lifegrid.dto.MonthlyAnalyticsDto;
import com.lifegrid.dto.ProductivityIntelligenceDto;
import com.lifegrid.dto.WeeklyAnalyticsDto;
import com.lifegrid.model.User;
import com.lifegrid.service.AnalyticsService;
import com.lifegrid.service.ProductivityIntelligenceService;
import com.lifegrid.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final ProductivityIntelligenceService productivityIntelligenceService;
    private final UserService userService;

    public AnalyticsController(AnalyticsService analyticsService,
                               ProductivityIntelligenceService productivityIntelligenceService,
                               UserService userService) {
        this.analyticsService = analyticsService;
        this.productivityIntelligenceService = productivityIntelligenceService;
        this.userService = userService;
    }

    @GetMapping("/weekly")
    public ResponseEntity<WeeklyAnalyticsDto> getWeeklyAnalytics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        User user = userService.getCurrentAuthenticatedUser();
        return ResponseEntity.ok(analyticsService.getWeeklyAnalytics(user, date));
    }

    @GetMapping("/monthly")
    public ResponseEntity<MonthlyAnalyticsDto> getMonthlyAnalytics(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        User user = userService.getCurrentAuthenticatedUser();
        return ResponseEntity.ok(analyticsService.getMonthlyAnalytics(user, year, month));
    }

    @GetMapping("/productivity")
    public ResponseEntity<ProductivityIntelligenceDto> getProductivityIntelligence(
            @RequestParam(required = false, defaultValue = "weekly") String period,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        User user = userService.getCurrentAuthenticatedUser();
        return ResponseEntity.ok(productivityIntelligenceService.getProductivityIntelligence(user, period, date));
    }
}
