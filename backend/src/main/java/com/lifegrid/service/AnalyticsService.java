package com.lifegrid.service;

import com.lifegrid.dto.DashboardSummaryDto;
import com.lifegrid.dto.TaskOccurrenceDto;
import com.lifegrid.dto.WeeklyAnalyticsDto;
import com.lifegrid.model.TaskOccurrence;
import com.lifegrid.model.User;
import com.lifegrid.model.enums.TaskStatus;
import com.lifegrid.repository.TaskOccurrenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private final TaskOccurrenceRepository taskOccurrenceRepository;
    private final TaskTrackingService taskTrackingService;

    private static final ZoneId KOLKATA_ZONE = ZoneId.of("Asia/Kolkata");

    public AnalyticsService(TaskOccurrenceRepository taskOccurrenceRepository,
                            TaskTrackingService taskTrackingService) {
        this.taskOccurrenceRepository = taskOccurrenceRepository;
        this.taskTrackingService = taskTrackingService;
    }

    @Transactional
    public DashboardSummaryDto getDashboardSummary(User user, LocalDate date) {
        if (date == null) {
            date = LocalDate.now(KOLKATA_ZONE);
        }

        List<TaskOccurrenceDto> todayTasks = taskTrackingService.getTasksForDate(user, date);

        long total = todayTasks.size();
        long completed = todayTasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.COMPLETED || t.getStatus() == TaskStatus.LATE_COMPLETED)
                .count();
        long pending = todayTasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.PENDING)
                .count();
        long missed = todayTasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.MISSED)
                .count();

        double completionPercentage = total > 0 ? Math.round(((double) completed / total * 100.0) * 10.0) / 10.0 : 0.0;

        LocalTime now = LocalTime.now(KOLKATA_ZONE);
        List<TaskOccurrenceDto> upcoming = todayTasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.PENDING && t.getScheduledEndTime().isAfter(now))
                .sorted(Comparator.comparing(TaskOccurrenceDto::getScheduledStartTime))
                .limit(5)
                .collect(Collectors.toList());

        return DashboardSummaryDto.builder()
                .date(date)
                .totalActivities(total)
                .completedActivities(completed)
                .pendingActivities(pending)
                .missedActivities(missed)
                .completionPercentage(completionPercentage)
                .upcomingActivities(upcoming)
                .allTodayActivities(todayTasks)
                .build();
    }

    @Transactional
    public WeeklyAnalyticsDto getWeeklyAnalytics(User user, LocalDate referenceDate) {
        if (referenceDate == null) {
            referenceDate = LocalDate.now(KOLKATA_ZONE);
        }

        LocalDate startOfWeek = referenceDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate endOfWeek = referenceDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));

        for (LocalDate d = startOfWeek; !d.isAfter(endOfWeek); d = d.plusDays(1)) {
            taskTrackingService.generateOccurrencesForDate(user, d);
        }

        List<TaskOccurrence> weeklyTasks = taskOccurrenceRepository
                .findByUserAndOccurrenceDateBetweenOrderByOccurrenceDateAscScheduledStartTimeAsc(user, startOfWeek, endOfWeek);

        long totalTasks = weeklyTasks.size();
        long completedTasks = weeklyTasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.COMPLETED || t.getStatus() == TaskStatus.LATE_COMPLETED)
                .count();
        long missedTasks = weeklyTasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.MISSED)
                .count();

        double overallCompletionRate = totalTasks > 0
                ? Math.round(((double) completedTasks / totalTasks * 100.0) * 10.0) / 10.0
                : 0.0;

        List<WeeklyAnalyticsDto.DailyStat> dailyStats = new ArrayList<>();
        Map<String, WeeklyAnalyticsDto.CategoryStat> categoryStats = new HashMap<>();

        String mostProductiveDay = "None";
        String leastProductiveDay = "None";
        double maxRate = -1;
        double minRate = 101;

        for (LocalDate d = startOfWeek; !d.isAfter(endOfWeek); d = d.plusDays(1)) {
            LocalDate currentDay = d;
            List<TaskOccurrence> dayTasks = weeklyTasks.stream()
                    .filter(t -> t.getOccurrenceDate().isEqual(currentDay))
                    .toList();

            long dayTotal = dayTasks.size();
            long dayCompleted = dayTasks.stream()
                    .filter(t -> t.getStatus() == TaskStatus.COMPLETED || t.getStatus() == TaskStatus.LATE_COMPLETED)
                    .count();
            long dayMissed = dayTasks.stream()
                    .filter(t -> t.getStatus() == TaskStatus.MISSED)
                    .count();

            double dayRate = dayTotal > 0 ? Math.round(((double) dayCompleted / dayTotal * 100.0) * 10.0) / 10.0 : 0.0;

            String dayName = currentDay.getDayOfWeek().name().substring(0, 3);

            dailyStats.add(WeeklyAnalyticsDto.DailyStat.builder()
                    .dayOfWeek(dayName)
                    .date(currentDay)
                    .total(dayTotal)
                    .completed(dayCompleted)
                    .missed(dayMissed)
                    .rate(dayRate)
                    .build());

            if (dayTotal > 0) {
                if (dayRate > maxRate) {
                    maxRate = dayRate;
                    mostProductiveDay = currentDay.getDayOfWeek().name() + " (" + dayRate + "%)";
                }
                if (dayRate < minRate) {
                    minRate = dayRate;
                    leastProductiveDay = currentDay.getDayOfWeek().name() + " (" + dayRate + "%)";
                }
            }
        }

        for (TaskOccurrence task : weeklyTasks) {
            String cat = task.getActivity().getCategory() != null ? task.getActivity().getCategory() : "General";
            WeeklyAnalyticsDto.CategoryStat stat = categoryStats.computeIfAbsent(cat,
                    k -> WeeklyAnalyticsDto.CategoryStat.builder().total(0).completed(0).rate(0).build());

            stat.setTotal(stat.getTotal() + 1);
            if (task.getStatus() == TaskStatus.COMPLETED || task.getStatus() == TaskStatus.LATE_COMPLETED) {
                stat.setCompleted(stat.getCompleted() + 1);
            }
        }

        categoryStats.forEach((cat, stat) -> {
            if (stat.getTotal() > 0) {
                stat.setRate(Math.round(((double) stat.getCompleted() / stat.getTotal() * 100.0) * 10.0) / 10.0);
            }
        });

        String feedback = generatePersonalizedFeedback(overallCompletionRate, totalTasks, completedTasks, missedTasks, mostProductiveDay, leastProductiveDay);

        return WeeklyAnalyticsDto.builder()
                .startDate(startOfWeek)
                .endDate(endOfWeek)
                .totalTasks(totalTasks)
                .completedTasks(completedTasks)
                .missedTasks(missedTasks)
                .overallCompletionRate(overallCompletionRate)
                .mostProductiveDay(mostProductiveDay)
                .leastProductiveDay(leastProductiveDay)
                .dailyStats(dailyStats)
                .categoryStats(categoryStats)
                .personalizedFeedback(feedback)
                .build();
    }

    private String generatePersonalizedFeedback(double rate, long total, long completed, long missed, String bestDay, String worstDay) {
        if (total == 0) {
            return "No activities scheduled for this week yet. Set up your weekly activities to start tracking productivity!";
        }

        StringBuilder sb = new StringBuilder();
        if (rate >= 85.0) {
            sb.append("🔥 Outstanding discipline! You achieved an exceptional ").append(rate).append("% completion rate. ");
            sb.append("Peak performance occurred on ").append(bestDay).append(". Keep this strong momentum going!");
        } else if (rate >= 65.0) {
            sb.append("👍 Solid progress! You completed ").append(completed).append(" out of ").append(total)
                    .append(" tasks (").append(rate).append("%). ");
            sb.append("Your strongest day was ").append(bestDay).append(". Try scheduling breaks before challenging tasks on ")
                    .append(worstDay).append(" to minimize missed activities.");
        } else if (rate >= 40.0) {
            sb.append("⚠️ Moderate completion (").append(rate).append("%). You had ").append(missed)
                    .append(" missed activities this week. Consider adjusting your time windows or setting customizable schedules to better match your actual routine.");
        } else {
            sb.append("💡 Room for improvement. With a ").append(rate).append("% completion rate, your schedule might be too packed. ")
                    .append("Try reducing daily load and utilizing the Late Completion feature to build steady momentum.");
        }
        return sb.toString();
    }
}
