package com.lifegrid.service;

import com.lifegrid.dto.DailyDensityDto;
import com.lifegrid.dto.StreakDto;
import com.lifegrid.model.TaskOccurrence;
import com.lifegrid.model.User;
import com.lifegrid.model.enums.TaskStatus;
import com.lifegrid.repository.TaskOccurrenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StreakService {

    private final TaskOccurrenceRepository taskOccurrenceRepository;
    private final TaskTrackingService taskTrackingService;

    public static final ZoneId KOLKATA_ZONE = ZoneId.of("Asia/Kolkata");

    public StreakService(TaskOccurrenceRepository taskOccurrenceRepository,
                         TaskTrackingService taskTrackingService) {
        this.taskOccurrenceRepository = taskOccurrenceRepository;
        this.taskTrackingService = taskTrackingService;
    }

    @Transactional(readOnly = true)
    public StreakDto getStreakDetails(User user) {
        LocalDate today = LocalDate.now(KOLKATA_ZONE);
        return calculateStreaks(user, today);
    }

    @Transactional(readOnly = true)
    public StreakDto calculateStreaks(User user, LocalDate referenceDate) {
        if (referenceDate == null) {
            referenceDate = LocalDate.now(KOLKATA_ZONE);
        }
        List<TaskOccurrence> allOccurrences = taskOccurrenceRepository.findByUserOrderByOccurrenceDateAsc(user);
        return calculateStreaksFromOccurrences(allOccurrences, referenceDate);
    }

    public StreakDto calculateStreaksFromOccurrences(List<TaskOccurrence> allOccurrences, LocalDate referenceDate) {
        if (referenceDate == null) {
            referenceDate = LocalDate.now(KOLKATA_ZONE);
        }
        if (allOccurrences == null) {
            allOccurrences = Collections.emptyList();
        }

        // Group by occurrence date
        Map<LocalDate, List<TaskOccurrence>> dateMap = allOccurrences.stream()
                .collect(Collectors.groupingBy(TaskOccurrence::getOccurrenceDate));

        long totalCompletedAllTime = allOccurrences.stream()
                .filter(t -> t.getStatus() == TaskStatus.COMPLETED || t.getStatus() == TaskStatus.LATE_COMPLETED)
                .count();
        long totalScheduledAllTime = allOccurrences.size();

        // 1. Calculate Current Streak
        int currentStreak = 0;
        boolean streakActiveToday = false;
        LocalDate lastCompletedDate = null;

        List<TaskOccurrence> todayTasks = dateMap.getOrDefault(referenceDate, Collections.emptyList());
        long todayCompleted = todayTasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.COMPLETED || t.getStatus() == TaskStatus.LATE_COMPLETED)
                .count();
        long todayPending = todayTasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.PENDING)
                .count();
        long todayMissed = todayTasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.MISSED)
                .count();

        LocalDate checkDate = referenceDate.minusDays(1);

        if (todayCompleted > 0) {
            currentStreak = 1;
            streakActiveToday = true;
            lastCompletedDate = referenceDate;
        } else if (!todayTasks.isEmpty() && todayPending == 0 && todayMissed > 0) {
            // All scheduled tasks for today have been missed
            currentStreak = 0;
            streakActiveToday = false;
            checkDate = null; // Streak broken immediately
        } else {
            // Today has tasks pending or no tasks scheduled; check backwards from yesterday
            streakActiveToday = false;
        }

        // Traverse backwards from checkDate
        int consecutiveRestDays = 0;
        while (checkDate != null) {
            List<TaskOccurrence> dayTasks = dateMap.getOrDefault(checkDate, Collections.emptyList());
            long completed = dayTasks.stream()
                    .filter(t -> t.getStatus() == TaskStatus.COMPLETED || t.getStatus() == TaskStatus.LATE_COMPLETED)
                    .count();
            long total = dayTasks.size();

            if (completed > 0) {
                currentStreak++;
                consecutiveRestDays = 0;
                if (lastCompletedDate == null) {
                    lastCompletedDate = checkDate;
                }
            } else if (total > 0) {
                // Scheduled activities existed but none completed: streak breaks
                break;
            } else {
                // No scheduled activities (rest day)
                consecutiveRestDays++;
                if (consecutiveRestDays > 2) {
                    // More than 2 consecutive unscheduled days ends the active streak
                    break;
                }
            }
            checkDate = checkDate.minusDays(1);
        }

        // 2. Calculate Longest Streak in history
        int longestStreak = 0;
        int runningStreak = 0;
        int historicalRestDays = 0;

        if (!allOccurrences.isEmpty()) {
            LocalDate minDate = allOccurrences.get(0).getOccurrenceDate();
            for (LocalDate d = minDate; !d.isAfter(referenceDate); d = d.plusDays(1)) {
                List<TaskOccurrence> dayTasks = dateMap.getOrDefault(d, Collections.emptyList());
                long completed = dayTasks.stream()
                        .filter(t -> t.getStatus() == TaskStatus.COMPLETED || t.getStatus() == TaskStatus.LATE_COMPLETED)
                        .count();
                long total = dayTasks.size();
                long pending = dayTasks.stream()
                        .filter(t -> t.getStatus() == TaskStatus.PENDING)
                        .count();

                if (d.equals(referenceDate) && completed == 0 && pending > 0) {
                    // Today is still in progress, evaluate streak as-is
                    longestStreak = Math.max(longestStreak, runningStreak);
                    break;
                }

                if (completed > 0) {
                    runningStreak++;
                    historicalRestDays = 0;
                    longestStreak = Math.max(longestStreak, runningStreak);
                } else if (total > 0) {
                    runningStreak = 0;
                    historicalRestDays = 0;
                } else {
                    historicalRestDays++;
                    if (historicalRestDays > 2) {
                        runningStreak = 0;
                    }
                }
            }
        }
        longestStreak = Math.max(longestStreak, currentStreak);

        // Find last completed date if still null
        if (lastCompletedDate == null) {
            lastCompletedDate = allOccurrences.stream()
                    .filter(t -> t.getStatus() == TaskStatus.COMPLETED || t.getStatus() == TaskStatus.LATE_COMPLETED)
                    .map(TaskOccurrence::getOccurrenceDate)
                    .max(LocalDate::compareTo)
                    .orElse(null);
        }

        // 3. Build 35-Day Heatmap (5 weeks * 7 days ending on current week's Sunday)
        LocalDate currentSunday = referenceDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
        LocalDate start35Days = currentSunday.minusDays(34); // Exactly 35 days (Monday to Sunday)

        List<DailyDensityDto> heatmapDays = new ArrayList<>(35);
        for (LocalDate d = start35Days; !d.isAfter(currentSunday); d = d.plusDays(1)) {
            List<TaskOccurrence> dayTasks = dateMap.getOrDefault(d, Collections.emptyList());
            long completed = dayTasks.stream()
                    .filter(t -> t.getStatus() == TaskStatus.COMPLETED || t.getStatus() == TaskStatus.LATE_COMPLETED)
                    .count();
            long total = dayTasks.size();
            boolean isFuture = d.isAfter(referenceDate);
            boolean isToday = d.equals(referenceDate);

            int densityLevel = calculateDensityLevel(completed, isFuture);

            heatmapDays.add(DailyDensityDto.builder()
                    .date(d)
                    .completedCount(completed)
                    .totalCount(total)
                    .densityLevel(densityLevel)
                    .qualified(!isFuture && completed > 0)
                    .isToday(isToday)
                    .isFuture(isFuture)
                    .build());
        }

        // 4. Build 365-Day Yearly Density
        LocalDate yearStart = referenceDate.minusDays(364);
        List<DailyDensityDto> yearlyDensity = new ArrayList<>(365);
        for (LocalDate d = yearStart; !d.isAfter(referenceDate); d = d.plusDays(1)) {
            List<TaskOccurrence> dayTasks = dateMap.getOrDefault(d, Collections.emptyList());
            long completed = dayTasks.stream()
                    .filter(t -> t.getStatus() == TaskStatus.COMPLETED || t.getStatus() == TaskStatus.LATE_COMPLETED)
                    .count();
            long total = dayTasks.size();
            boolean isToday = d.equals(referenceDate);

            int densityLevel = calculateDensityLevel(completed, false);

            yearlyDensity.add(DailyDensityDto.builder()
                    .date(d)
                    .completedCount(completed)
                    .totalCount(total)
                    .densityLevel(densityLevel)
                    .qualified(completed > 0)
                    .isToday(isToday)
                    .isFuture(false)
                    .build());
        }

        // 5. Generate summary message
        String summaryMessage = generateSummaryMessage(currentStreak, streakActiveToday);

        return StreakDto.builder()
                .currentStreak(currentStreak)
                .longestStreak(longestStreak)
                .streakActiveToday(streakActiveToday)
                .lastCompletedDate(lastCompletedDate)
                .summaryMessage(summaryMessage)
                .heatmapDays(heatmapDays)
                .yearlyDensity(yearlyDensity)
                .totalCompletedTasks(totalCompletedAllTime)
                .totalScheduledTasks(totalScheduledAllTime)
                .build();
    }

    private int calculateDensityLevel(long completedCount, boolean isFuture) {
        if (isFuture || completedCount <= 0) {
            return 0;
        }
        if (completedCount >= 7) {
            return 4;
        }
        if (completedCount >= 5) {
            return 3;
        }
        if (completedCount >= 3) {
            return 2;
        }
        return 1;
    }

    private String generateSummaryMessage(int currentStreak, boolean streakActiveToday) {
        if (currentStreak >= 14) {
            return "🔥 Unstoppable! " + currentStreak + "-day streak! Exceptional consistency!";
        }
        if (currentStreak >= 7) {
            return "🔥 On Fire! " + currentStreak + "-day streak! A full week of consistency!";
        }
        if (currentStreak >= 3) {
            return "⚡ Great Consistency! " + currentStreak + " days in a row!";
        }
        if (currentStreak >= 1) {
            if (streakActiveToday) {
                return "✨ Active Streak! " + currentStreak + " day" + (currentStreak > 1 ? "s" : "") + " recorded!";
            } else {
                return "⚡ Keep the flame alive! Complete your activities today to extend your " + currentStreak + "-day streak.";
            }
        }
        return "🌱 Start your streak today! Complete your scheduled activities to ignite the flame.";
    }
}
