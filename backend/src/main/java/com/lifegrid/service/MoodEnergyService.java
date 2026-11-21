package com.lifegrid.service;

import com.lifegrid.dto.MonthlyMoodEnergyDto;
import com.lifegrid.dto.MoodEnergyDto;
import com.lifegrid.dto.MoodEnergyRequest;
import com.lifegrid.model.MoodEnergyLog;
import com.lifegrid.model.User;
import com.lifegrid.repository.MoodEnergyLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class MoodEnergyService {

    private final MoodEnergyLogRepository moodEnergyLogRepository;

    public static final ZoneId KOLKATA_ZONE = ZoneId.of("Asia/Kolkata");

    public MoodEnergyService(MoodEnergyLogRepository moodEnergyLogRepository) {
        this.moodEnergyLogRepository = moodEnergyLogRepository;
    }

    @Transactional
    public MoodEnergyDto saveOrUpdateCheckIn(User user, MoodEnergyRequest request) {
        if (request.getMoodScore() < 1 || request.getMoodScore() > 10) {
            throw new IllegalArgumentException("Mood score must be between 1 and 10");
        }
        if (request.getEnergyScore() < 1 || request.getEnergyScore() > 10) {
            throw new IllegalArgumentException("Energy score must be between 1 and 10");
        }

        LocalDate targetDate = request.getDate() != null ? request.getDate() : LocalDate.now(KOLKATA_ZONE);

        Optional<MoodEnergyLog> existing = moodEnergyLogRepository.findByUserAndLogDate(user, targetDate);

        MoodEnergyLog logToSave;
        if (existing.isPresent()) {
            logToSave = existing.get();
            logToSave.setMoodScore(request.getMoodScore());
            logToSave.setEnergyScore(request.getEnergyScore());
            logToSave.setNotes(request.getNotes());
        } else {
            logToSave = MoodEnergyLog.builder()
                    .user(user)
                    .logDate(targetDate)
                    .moodScore(request.getMoodScore())
                    .energyScore(request.getEnergyScore())
                    .notes(request.getNotes())
                    .build();
        }

        MoodEnergyLog saved = moodEnergyLogRepository.save(logToSave);
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public MoodEnergyDto getCheckInForDate(User user, LocalDate date) {
        if (date == null) {
            date = LocalDate.now(KOLKATA_ZONE);
        }
        return moodEnergyLogRepository.findByUserAndLogDate(user, date)
                .map(this::toDto)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public MonthlyMoodEnergyDto getMonthlySummary(User user, Integer year, Integer month) {
        LocalDate now = LocalDate.now(KOLKATA_ZONE);
        int y = (year != null && year >= 2000 && year <= 2100) ? year : now.getYear();
        int m = (month != null && month >= 1 && month <= 12) ? month : now.getMonthValue();

        LocalDate startDate = LocalDate.of(y, m, 1);
        LocalDate endDate = startDate.with(TemporalAdjusters.lastDayOfMonth());

        List<MoodEnergyLog> logs = moodEnergyLogRepository.findByUserAndLogDateBetweenOrderByLogDateAsc(user, startDate, endDate);
        return calculateMonthlySummary(y, m, logs);
    }

    public MonthlyMoodEnergyDto calculateMonthlySummary(int year, int month, List<MoodEnergyLog> logs) {
        if (logs == null) {
            logs = Collections.emptyList();
        }

        int daysInMonth = LocalDate.of(year, month, 1).lengthOfMonth();
        int totalCheckIns = logs.size();

        double avgMood = 0.0;
        double avgEnergy = 0.0;

        if (totalCheckIns > 0) {
            avgMood = logs.stream().mapToInt(MoodEnergyLog::getMoodScore).average().orElse(0.0);
            avgEnergy = logs.stream().mapToInt(MoodEnergyLog::getEnergyScore).average().orElse(0.0);

            avgMood = Math.round(avgMood * 10.0) / 10.0;
            avgEnergy = Math.round(avgEnergy * 10.0) / 10.0;
        }

        List<MoodEnergyDto> dtoList = logs.stream()
                .map(this::toDto)
                .collect(Collectors.toList());

        return MonthlyMoodEnergyDto.builder()
                .year(year)
                .month(month)
                .averageMood(avgMood)
                .averageEnergy(avgEnergy)
                .totalCheckIns(totalCheckIns)
                .daysInMonth(daysInMonth)
                .dailyLogs(dtoList)
                .build();
    }

    public MoodEnergyDto toDto(MoodEnergyLog log) {
        if (log == null) return null;
        return MoodEnergyDto.builder()
                .id(log.getId())
                .date(log.getLogDate())
                .moodScore(log.getMoodScore())
                .energyScore(log.getEnergyScore())
                .notes(log.getNotes())
                .createdAt(log.getCreatedAt())
                .updatedAt(log.getUpdatedAt())
                .build();
    }
}
