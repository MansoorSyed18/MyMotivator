package com.lifegrid.controller;

import com.lifegrid.dto.MonthlyMoodEnergyDto;
import com.lifegrid.dto.MoodEnergyDto;
import com.lifegrid.dto.MoodEnergyRequest;
import com.lifegrid.model.User;
import com.lifegrid.service.MoodEnergyService;
import com.lifegrid.service.UserService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/mood")
public class MoodEnergyController {

    private final MoodEnergyService moodEnergyService;
    private final UserService userService;

    public MoodEnergyController(MoodEnergyService moodEnergyService, UserService userService) {
        this.moodEnergyService = moodEnergyService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<MoodEnergyDto> saveOrUpdateCheckIn(@Valid @RequestBody MoodEnergyRequest request) {
        User user = userService.getCurrentAuthenticatedUser();
        return ResponseEntity.ok(moodEnergyService.saveOrUpdateCheckIn(user, request));
    }

    @GetMapping("/today")
    public ResponseEntity<MoodEnergyDto> getTodayCheckIn() {
        User user = userService.getCurrentAuthenticatedUser();
        MoodEnergyDto dto = moodEnergyService.getCheckInForDate(user, null);
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    public ResponseEntity<MoodEnergyDto> getCheckInForDate(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        User user = userService.getCurrentAuthenticatedUser();
        MoodEnergyDto dto = moodEnergyService.getCheckInForDate(user, date);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/monthly")
    public ResponseEntity<MonthlyMoodEnergyDto> getMonthlySummary(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        User user = userService.getCurrentAuthenticatedUser();
        return ResponseEntity.ok(moodEnergyService.getMonthlySummary(user, year, month));
    }
}
