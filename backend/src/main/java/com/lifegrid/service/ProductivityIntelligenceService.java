package com.lifegrid.service;

import com.lifegrid.dto.*;
import com.lifegrid.model.MoodEnergyLog;
import com.lifegrid.model.TaskOccurrence;
import com.lifegrid.model.User;
import com.lifegrid.model.enums.TaskStatus;
import com.lifegrid.repository.MoodEnergyLogRepository;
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
public class ProductivityIntelligenceService {

    private final TaskOccurrenceRepository taskOccurrenceRepository;
    private final MoodEnergyLogRepository moodEnergyLogRepository;
    private final StreakService streakService;
    private final TaskTrackingService taskTrackingService;

    public static final ZoneId KOLKATA_ZONE = ZoneId.of("Asia/Kolkata");

    public ProductivityIntelligenceService(TaskOccurrenceRepository taskOccurrenceRepository,
                                           MoodEnergyLogRepository moodEnergyLogRepository,
                                           StreakService streakService,
                                           TaskTrackingService taskTrackingService) {
        this.taskOccurrenceRepository = taskOccurrenceRepository;
        this.moodEnergyLogRepository = moodEnergyLogRepository;
        this.streakService = streakService;
        this.taskTrackingService = taskTrackingService;
    }

    @Transactional
    public ProductivityIntelligenceDto getProductivityIntelligence(User user, String periodParam, LocalDate referenceDate) {
        if (referenceDate == null) {
            referenceDate = LocalDate.now(KOLKATA_ZONE);
        }

        String period = "monthly".equalsIgnoreCase(periodParam) ? "MONTHLY" : "WEEKLY";

        LocalDate startDate;
        LocalDate endDate;
        LocalDate prevStartDate;
        LocalDate prevEndDate;

        if ("MONTHLY".equals(period)) {
            startDate = referenceDate.withDayOfMonth(1);
            endDate = referenceDate.with(TemporalAdjusters.lastDayOfMonth());
            prevStartDate = startDate.minusMonths(1);
            prevEndDate = prevStartDate.with(TemporalAdjusters.lastDayOfMonth());
        } else {
            startDate = referenceDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            endDate = referenceDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
            prevStartDate = startDate.minusWeeks(1);
            prevEndDate = endDate.minusWeeks(1);
        }

        // Generate occurrences up to today if in range
        LocalDate today = LocalDate.now(KOLKATA_ZONE);
        if (taskTrackingService != null) {
            LocalDate genEnd = endDate.isAfter(today) ? today : endDate;
            for (LocalDate d = startDate; !d.isAfter(genEnd); d = d.plusDays(1)) {
                taskTrackingService.generateOccurrencesForDate(user, d);
            }
        }

        List<TaskOccurrence> currentTasks = taskOccurrenceRepository
                .findByUserAndOccurrenceDateBetweenOrderByOccurrenceDateAscScheduledStartTimeAsc(user, startDate, endDate);
        List<TaskOccurrence> prevTasks = taskOccurrenceRepository
                .findByUserAndOccurrenceDateBetweenOrderByOccurrenceDateAscScheduledStartTimeAsc(user, prevStartDate, prevEndDate);
        List<MoodEnergyLog> moodLogs = moodEnergyLogRepository
                .findByUserAndLogDateBetweenOrderByLogDateAsc(user, startDate, endDate);
        StreakDto streakDto = streakService != null ? streakService.calculateStreaks(user, referenceDate) : new StreakDto();

        return calculateProductivityIntelligence(period, startDate, endDate, currentTasks, prevTasks, moodLogs, streakDto, today);
    }

    public ProductivityIntelligenceDto calculateProductivityIntelligence(
            String period, LocalDate startDate, LocalDate endDate,
            List<TaskOccurrence> currentTasks, List<TaskOccurrence> prevTasks,
            List<MoodEnergyLog> moodLogs, StreakDto streakDto, LocalDate today) {

        if (currentTasks == null) currentTasks = Collections.emptyList();
        if (prevTasks == null) prevTasks = Collections.emptyList();
        if (moodLogs == null) moodLogs = Collections.emptyList();

        // 1. Task Productivity Metrics
        long totalScheduled = currentTasks.size();
        long totalCompleted = currentTasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.COMPLETED || t.getStatus() == TaskStatus.LATE_COMPLETED)
                .count();
        long totalMissed = currentTasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.MISSED)
                .count();
        long totalPending = currentTasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.PENDING)
                .count();

        double overallCompletionRate = totalScheduled > 0
                ? round((totalCompleted * 100.0) / totalScheduled)
                : 0.0;

        // 2. Time-Based Productivity
        List<TimeWindowProductivityDto> timeWindows = calculateTimeWindows(currentTasks);
        String bestTimePeriod = "Balanced / Insufficient Data";
        String lowestTimePeriod = "None";

        TimeWindowProductivityDto best = timeWindows.stream()
                .filter(w -> w.getTotalScheduled() > 0)
                .max(Comparator.comparingDouble(TimeWindowProductivityDto::getCompletionRate))
                .orElse(null);

        TimeWindowProductivityDto lowest = timeWindows.stream()
                .filter(w -> w.getTotalScheduled() > 0)
                .min(Comparator.comparingDouble(TimeWindowProductivityDto::getCompletionRate))
                .orElse(null);

        if (best != null && best.getTotalScheduled() > 0) {
            best.setBest(true);
            bestTimePeriod = best.getWindowName();
        }
        if (lowest != null && lowest.getTotalScheduled() > 0 && lowest != best) {
            lowest.setLowest(true);
            lowestTimePeriod = lowest.getWindowName();
        }

        // 3. Mood & Energy Correlation
        MoodEnergyCorrelationDto moodEnergyCorrelation = calculateMoodEnergyCorrelation(currentTasks, moodLogs);

        // 4. Consistency Analysis
        long prevScheduled = prevTasks.size();
        long prevCompleted = prevTasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.COMPLETED || t.getStatus() == TaskStatus.LATE_COMPLETED)
                .count();
        double prevRate = prevScheduled > 0 ? round((prevCompleted * 100.0) / prevScheduled) : 0.0;
        double changePercentage = prevScheduled > 0 ? round(overallCompletionRate - prevRate) : 0.0;

        String trendDirection;
        if (prevScheduled == 0) {
            trendDirection = "NO_PRIOR_DATA";
        } else if (changePercentage >= 5.0) {
            trendDirection = "IMPROVED";
        } else if (changePercentage <= -5.0) {
            trendDirection = "DECLINED";
        } else {
            trendDirection = "STABLE";
        }

        int currStreak = streakDto != null ? streakDto.getCurrentStreak() : 0;
        int longStreak = streakDto != null ? streakDto.getLongestStreak() : 0;

        ConsistencyAnalysisDto consistency = ConsistencyAnalysisDto.builder()
                .currentStreak(currStreak)
                .longestStreak(longStreak)
                .periodConsistencyRate(overallCompletionRate)
                .previousPeriodConsistencyRate(prevRate)
                .changePercentage(changePercentage)
                .trendDirection(trendDirection)
                .summaryMessage(currStreak >= 3 ? "🔥 " + currStreak + "-day streak active!" : "Keep completing routines to build momentum.")
                .build();

        // 5. Daily Trend List
        List<DailyProductivityTrendDto> dailyTrends = buildDailyTrends(startDate, endDate, currentTasks, moodLogs);

        // 6. Data Coverage & Sufficiency Check
        boolean hasEnoughData = totalScheduled >= 3;
        String dataCoverageSummary = hasEnoughData
                ? totalScheduled + " activities tracked across " + dailyTrends.size() + " days"
                : "Limited activity records in selected period (" + totalScheduled + " scheduled). Insights will refine with continued tracking.";

        // 7. Rule-Based Insights Generation
        List<InsightDto> insights = generateInsights(period, totalScheduled, overallCompletionRate,
                timeWindows, bestTimePeriod, lowestTimePeriod, moodEnergyCorrelation,
                consistency, prevScheduled, prevRate);

        return ProductivityIntelligenceDto.builder()
                .period(period)
                .startDate(startDate)
                .endDate(endDate)
                .totalScheduled(totalScheduled)
                .totalCompleted(totalCompleted)
                .totalMissed(totalMissed)
                .totalPending(totalPending)
                .overallCompletionRate(overallCompletionRate)
                .timeWindows(timeWindows)
                .bestTimePeriod(bestTimePeriod)
                .lowestTimePeriod(lowestTimePeriod)
                .moodEnergyCorrelation(moodEnergyCorrelation)
                .consistency(consistency)
                .dailyTrends(dailyTrends)
                .insights(insights)
                .hasEnoughData(hasEnoughData)
                .dataCoverageSummary(dataCoverageSummary)
                .build();
    }

    private List<TimeWindowProductivityDto> calculateTimeWindows(List<TaskOccurrence> tasks) {
        long morningSched = 0, morningComp = 0, morningMiss = 0;
        long afternoonSched = 0, afternoonComp = 0, afternoonMiss = 0;
        long eveningSched = 0, eveningComp = 0, eveningMiss = 0;

        for (TaskOccurrence t : tasks) {
            LocalTime time = t.getScheduledStartTime();
            boolean isComp = t.getStatus() == TaskStatus.COMPLETED || t.getStatus() == TaskStatus.LATE_COMPLETED;
            boolean isMiss = t.getStatus() == TaskStatus.MISSED;

            if (time != null && !time.isBefore(LocalTime.of(5, 0)) && time.isBefore(LocalTime.of(12, 0))) {
                morningSched++;
                if (isComp) morningComp++;
                if (isMiss) morningMiss++;
            } else if (time != null && !time.isBefore(LocalTime.of(12, 0)) && time.isBefore(LocalTime.of(17, 0))) {
                afternoonSched++;
                if (isComp) afternoonComp++;
                if (isMiss) afternoonMiss++;
            } else {
                eveningSched++;
                if (isComp) eveningComp++;
                if (isMiss) eveningMiss++;
            }
        }

        double morningRate = morningSched > 0 ? round((morningComp * 100.0) / morningSched) : 0.0;
        double afternoonRate = afternoonSched > 0 ? round((afternoonComp * 100.0) / afternoonSched) : 0.0;
        double eveningRate = eveningSched > 0 ? round((eveningComp * 100.0) / eveningSched) : 0.0;

        return List.of(
                TimeWindowProductivityDto.builder()
                        .windowName("Morning")
                        .timeRange("5:00 AM – 12:00 PM")
                        .totalScheduled(morningSched)
                        .totalCompleted(morningComp)
                        .totalMissed(morningMiss)
                        .completionRate(morningRate)
                        .build(),
                TimeWindowProductivityDto.builder()
                        .windowName("Afternoon")
                        .timeRange("12:00 PM – 5:00 PM")
                        .totalScheduled(afternoonSched)
                        .totalCompleted(afternoonComp)
                        .totalMissed(afternoonMiss)
                        .completionRate(afternoonRate)
                        .build(),
                TimeWindowProductivityDto.builder()
                        .windowName("Evening")
                        .timeRange("5:00 PM – 11:59 PM")
                        .totalScheduled(eveningSched)
                        .totalCompleted(eveningComp)
                        .totalMissed(eveningMiss)
                        .completionRate(eveningRate)
                        .build()
        );
    }

    private MoodEnergyCorrelationDto calculateMoodEnergyCorrelation(List<TaskOccurrence> tasks, List<MoodEnergyLog> moodLogs) {
        if (tasks.isEmpty() || moodLogs.isEmpty()) {
            return MoodEnergyCorrelationDto.builder()
                    .hasSufficientMoodData(false)
                    .correlationInsight("Log your mood and energy daily on the Dashboard to reveal correlation patterns.")
                    .totalCorrelationDays(0)
                    .build();
        }

        Map<LocalDate, List<TaskOccurrence>> tasksByDate = tasks.stream()
                .collect(Collectors.groupingBy(TaskOccurrence::getOccurrenceDate));
        Map<LocalDate, MoodEnergyLog> moodByDate = moodLogs.stream()
                .collect(Collectors.toMap(MoodEnergyLog::getLogDate, m -> m, (a, b) -> a));

        List<Integer> highMoods = new ArrayList<>();
        List<Integer> highEnergies = new ArrayList<>();
        List<Integer> lowMoods = new ArrayList<>();
        List<Integer> lowEnergies = new ArrayList<>();
        int matchedDays = 0;

        for (Map.Entry<LocalDate, List<TaskOccurrence>> entry : tasksByDate.entrySet()) {
            LocalDate d = entry.getKey();
            MoodEnergyLog log = moodByDate.get(d);
            if (log == null) continue;

            matchedDays++;
            List<TaskOccurrence> dayTasks = entry.getValue();
            long comp = dayTasks.stream()
                    .filter(t -> t.getStatus() == TaskStatus.COMPLETED || t.getStatus() == TaskStatus.LATE_COMPLETED)
                    .count();
            double rate = dayTasks.size() > 0 ? (comp * 100.0) / dayTasks.size() : 0.0;

            if (rate >= 60.0) {
                highMoods.add(log.getMoodScore());
                highEnergies.add(log.getEnergyScore());
            } else {
                lowMoods.add(log.getMoodScore());
                lowEnergies.add(log.getEnergyScore());
            }
        }

        boolean hasSufficient = matchedDays >= 2 && (!highEnergies.isEmpty() || !lowEnergies.isEmpty());

        Double avgMoodHigh = highMoods.isEmpty() ? null : round(highMoods.stream().mapToInt(Integer::intValue).average().orElse(0.0));
        Double avgMoodLow = lowMoods.isEmpty() ? null : round(lowMoods.stream().mapToInt(Integer::intValue).average().orElse(0.0));
        Double avgEnergyHigh = highEnergies.isEmpty() ? null : round(highEnergies.stream().mapToInt(Integer::intValue).average().orElse(0.0));
        Double avgEnergyLow = lowEnergies.isEmpty() ? null : round(lowEnergies.stream().mapToInt(Integer::intValue).average().orElse(0.0));

        String insight;
        if (!hasSufficient) {
            insight = "Continue recording mood and energy check-ins to build meaningful correlation data.";
        } else if (avgEnergyHigh != null && avgEnergyLow != null && avgEnergyHigh > avgEnergyLow) {
            insight = "On days with high completion (>=60%), your recorded energy averaged " + avgEnergyHigh + "/10 compared to " + avgEnergyLow + "/10 on slower days.";
        } else if (avgMoodHigh != null && avgMoodLow != null && avgMoodHigh > avgMoodLow) {
            insight = "High completion days coincided with an average mood score of " + avgMoodHigh + "/10 versus " + avgMoodLow + "/10 on lower completion days.";
        } else {
            insight = "Habit execution remained steady across various recorded energy levels.";
        }

        return MoodEnergyCorrelationDto.builder()
                .avgMoodHighProductivityDays(avgMoodHigh)
                .avgMoodLowProductivityDays(avgMoodLow)
                .avgEnergyHighProductivityDays(avgEnergyHigh)
                .avgEnergyLowProductivityDays(avgEnergyLow)
                .totalCorrelationDays(matchedDays)
                .hasSufficientMoodData(hasSufficient)
                .correlationInsight(insight)
                .build();
    }

    private List<DailyProductivityTrendDto> buildDailyTrends(
            LocalDate startDate, LocalDate endDate,
            List<TaskOccurrence> tasks, List<MoodEnergyLog> moodLogs) {

        Map<LocalDate, List<TaskOccurrence>> tasksByDate = tasks.stream()
                .collect(Collectors.groupingBy(TaskOccurrence::getOccurrenceDate));
        Map<LocalDate, MoodEnergyLog> moodByDate = moodLogs.stream()
                .collect(Collectors.toMap(MoodEnergyLog::getLogDate, m -> m, (a, b) -> a));

        List<DailyProductivityTrendDto> trends = new ArrayList<>();
        for (LocalDate d = startDate; !d.isAfter(endDate); d = d.plusDays(1)) {
            List<TaskOccurrence> dayTasks = tasksByDate.getOrDefault(d, Collections.emptyList());
            MoodEnergyLog moodLog = moodByDate.get(d);

            long total = dayTasks.size();
            long completed = dayTasks.stream()
                    .filter(t -> t.getStatus() == TaskStatus.COMPLETED || t.getStatus() == TaskStatus.LATE_COMPLETED)
                    .count();
            long missed = dayTasks.stream()
                    .filter(t -> t.getStatus() == TaskStatus.MISSED)
                    .count();
            double rate = total > 0 ? round((completed * 100.0) / total) : 0.0;

            trends.add(DailyProductivityTrendDto.builder()
                    .date(d)
                    .dayOfWeek(d.getDayOfWeek().toString().substring(0, 3))
                    .totalScheduled(total)
                    .completed(completed)
                    .missed(missed)
                    .completionRate(rate)
                    .moodScore(moodLog != null ? moodLog.getMoodScore() : null)
                    .energyScore(moodLog != null ? moodLog.getEnergyScore() : null)
                    .build());
        }
        return trends;
    }

    private List<InsightDto> generateInsights(
            String period, long totalScheduled, double completionRate,
            List<TimeWindowProductivityDto> timeWindows,
            String bestTimePeriod, String lowestTimePeriod,
            MoodEnergyCorrelationDto correlation,
            ConsistencyAnalysisDto consistency,
            long prevScheduled, double prevRate) {

        List<InsightDto> insights = new ArrayList<>();

        if (totalScheduled == 0) {
            insights.add(InsightDto.builder()
                    .id("NO_SCHEDULED_ACTIVITIES")
                    .title("Ready to Plan")
                    .message("No activities are scheduled in this " + period.toLowerCase() + " period.")
                    .explanation("Create fixed weekly or date-range routines to activate productivity analytics.")
                    .category("TREND")
                    .type("NEUTRAL")
                    .icon("calendar")
                    .build());
            return insights;
        }

        // 1. Time of Day Peak
        TimeWindowProductivityDto best = timeWindows.stream().filter(TimeWindowProductivityDto::isBest).findFirst().orElse(null);
        TimeWindowProductivityDto lowest = timeWindows.stream().filter(TimeWindowProductivityDto::isLowest).findFirst().orElse(null);

        if (best != null && best.getTotalScheduled() >= 2 && best.getCompletionRate() > 0) {
            insights.add(InsightDto.builder()
                    .id("TIME_PEAK_" + best.getWindowName().toUpperCase())
                    .title(best.getWindowName() + " Peak Window")
                    .message("You execute best during the " + best.getWindowName().toLowerCase() + " with a " + best.getCompletionRate() + "% completion rate.")
                    .explanation("Schedule your most challenging or high-priority habits during your peak window (" + best.getTimeRange() + ").")
                    .category("TIME_OF_DAY")
                    .type("POSITIVE")
                    .icon("sun")
                    .build());
        }

        if (lowest != null && lowest.getTotalScheduled() >= 2 && lowest.getCompletionRate() < 50.0 && !lowest.getWindowName().equals(bestTimePeriod)) {
            insights.add(InsightDto.builder()
                    .id("TIME_CHALLENGE_" + lowest.getWindowName().toUpperCase())
                    .title(lowest.getWindowName() + " Pacing Opportunity")
                    .message("Task completion in the " + lowest.getWindowName().toLowerCase() + " drops to " + lowest.getCompletionRate() + "%.")
                    .explanation("Review your " + lowest.getWindowName().toLowerCase() + " commitments. Keeping afternoon/evening routines lighter can prevent overload.")
                    .category("TIME_OF_DAY")
                    .type("IMPROVEMENT")
                    .icon("alert-circle")
                    .build());
        }

        // 2. Mood & Energy Observed Association
        if (correlation != null && correlation.isHasSufficientMoodData()) {
            if (correlation.getAvgEnergyHighProductivityDays() != null && correlation.getAvgEnergyLowProductivityDays() != null
                    && correlation.getAvgEnergyHighProductivityDays() > correlation.getAvgEnergyLowProductivityDays()) {
                insights.add(InsightDto.builder()
                        .id("ENERGY_ASSOCIATION")
                        .title("Energy & Task Follow-Through")
                        .message("Your high-completion days coincided with an average energy rating of " + correlation.getAvgEnergyHighProductivityDays() + "/10.")
                        .explanation("Maintaining physical rest, regular hydration, and timely breaks strongly aligns with consistent habit completion.")
                        .category("MOOD_ENERGY")
                        .type("POSITIVE")
                        .icon("zap")
                        .build());
            } else if (correlation.getAvgMoodHighProductivityDays() != null) {
                insights.add(InsightDto.builder()
                        .id("MOOD_ASSOCIATION")
                        .title("Emotional Well-Being Alignment")
                        .message("Average mood on productive days reached " + correlation.getAvgMoodHighProductivityDays() + "/10.")
                        .explanation("Acknowledging daily wins reinforces a sustainable and positive mindset for habit formation.")
                        .category("MOOD_ENERGY")
                        .type("POSITIVE")
                        .icon("smile")
                        .build());
            }
        }

        // 3. Period-over-Period Progression
        if ("IMPROVED".equals(consistency.getTrendDirection())) {
            insights.add(InsightDto.builder()
                    .id("TREND_IMPROVED")
                    .title("Upward Momentum")
                    .message("Your completion rate increased by +" + consistency.getChangePercentage() + "% compared to the prior " + period.toLowerCase() + ".")
                    .explanation("Progression from " + prevRate + "% to " + completionRate + "% demonstrates growing consistency and follow-through.")
                    .category("TREND")
                    .type("POSITIVE")
                    .icon("trending-up")
                    .build());
        } else if ("DECLINED".equals(consistency.getTrendDirection())) {
            insights.add(InsightDto.builder()
                    .id("TREND_DECLINED")
                    .title("Consistency Recovery Focus")
                    .message("Completion changed by " + consistency.getChangePercentage() + "% compared to last " + period.toLowerCase() + ".")
                    .explanation("A slight dip from " + prevRate + "% to " + completionRate + "%. Refocus on your 1 or 2 core non-negotiable habits to regain rhythm.")
                    .category("TREND")
                    .type("IMPROVEMENT")
                    .icon("trending-down")
                    .build());
        }

        // 4. Streak Continuity
        if (consistency.getCurrentStreak() >= 3) {
            insights.add(InsightDto.builder()
                    .id("STREAK_MOMENTUM")
                    .title("Consistency Streak Active")
                    .message("You have logged completed routines for " + consistency.getCurrentStreak() + " consecutive active days!")
                    .explanation("Unbroken chains lower mental resistance and turn deliberate efforts into automatic routines.")
                    .category("CONSISTENCY")
                    .type("POSITIVE")
                    .icon("flame")
                    .build());
        }

        // 5. Baseline prompt if fewer than 3 insights generated
        if (insights.size() < 2) {
            insights.add(InsightDto.builder()
                    .id("GENERAL_CONSISTENCY")
                    .title("Pacing & Schedule Balance")
                    .message("Overall completion rate is currently " + completionRate + "% across " + totalScheduled + " activities.")
                    .explanation("Maintain your scheduled routines throughout the week to deepen your personalized behavioral analytics.")
                    .category("CONSISTENCY")
                    .type("NEUTRAL")
                    .icon("check-circle")
                    .build());
        }

        return insights;
    }

    private static double round(double val) {
        return Math.round(val * 10.0) / 10.0;
    }
}
