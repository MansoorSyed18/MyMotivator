package com.lifegrid.service;

import com.lifegrid.dto.DashboardSummaryDto;
import com.lifegrid.dto.MonthlyAnalyticsDto;
import com.lifegrid.dto.TaskOccurrenceDto;
import com.lifegrid.dto.WeeklyAnalyticsDto;
import com.lifegrid.model.Activity;
import com.lifegrid.model.TaskOccurrence;
import com.lifegrid.model.User;
import com.lifegrid.model.enums.ScheduleType;
import com.lifegrid.model.enums.TaskStatus;
import com.lifegrid.repository.ActivityRepository;
import com.lifegrid.repository.TaskOccurrenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private final TaskOccurrenceRepository taskOccurrenceRepository;
    private final ActivityRepository activityRepository;
    private final TaskTrackingService taskTrackingService;

    private static final ZoneId KOLKATA_ZONE = ZoneId.of("Asia/Kolkata");

    public AnalyticsService(TaskOccurrenceRepository taskOccurrenceRepository,
                            ActivityRepository activityRepository,
                            TaskTrackingService taskTrackingService) {
        this.taskOccurrenceRepository = taskOccurrenceRepository;
        this.activityRepository = activityRepository;
        this.taskTrackingService = taskTrackingService;
    }

    private double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }

    @Transactional
    public DashboardSummaryDto getDashboardSummary(User user, LocalDate date) {
        LocalDate today = LocalDate.now(KOLKATA_ZONE);
        if (date == null) {
            date = today;
        }

        final LocalDate targetDate = date;
        boolean isFuture = targetDate.isAfter(today);
        List<TaskOccurrenceDto> dayTasks = isFuture
                ? Collections.emptyList()
                : taskTrackingService.getTasksForDate(user, targetDate);

        long total;
        long onTimeCompleted = 0;
        long lateCompleted = 0;
        long pending = 0;
        long missed = 0;
        long upcomingCount = 0;
        long eligible;

        if (isFuture) {
            List<Activity> activeActivities = activityRepository.findByUserAndActiveTrue(user);
            String dayOfWeek = targetDate.getDayOfWeek().name();
            upcomingCount = activeActivities.stream()
                    .filter(a -> isScheduledOnDate(a, targetDate, dayOfWeek))
                    .count();
            total = upcomingCount;
            eligible = 0;
        } else {
            total = dayTasks.size();
            onTimeCompleted = dayTasks.stream().filter(t -> t.getStatus() == TaskStatus.COMPLETED).count();
            lateCompleted = dayTasks.stream().filter(t -> t.getStatus() == TaskStatus.LATE_COMPLETED).count();
            pending = dayTasks.stream().filter(t -> t.getStatus() == TaskStatus.PENDING).count();
            missed = dayTasks.stream().filter(t -> t.getStatus() == TaskStatus.MISSED).count();
            eligible = total;
        }

        long completedTotal = onTimeCompleted + lateCompleted;
        double completionPercentage = eligible > 0 ? round1((double) completedTotal / eligible * 100.0) : 0.0;

        LocalTime now = LocalTime.now(KOLKATA_ZONE);
        List<TaskOccurrenceDto> upcoming = isFuture
                ? Collections.emptyList()
                : dayTasks.stream()
                    .filter(t -> t.getStatus() == TaskStatus.PENDING && t.getScheduledEndTime().isAfter(now))
                    .sorted(Comparator.comparing(TaskOccurrenceDto::getScheduledStartTime))
                    .limit(5)
                    .collect(Collectors.toList());

        return DashboardSummaryDto.builder()
                .date(date)
                .totalActivities(total)
                .eligibleActivities(eligible)
                .completedActivities(completedTotal)
                .lateCompletedActivities(lateCompleted)
                .pendingActivities(pending)
                .missedActivities(missed)
                .upcomingCount(upcomingCount)
                .completionPercentage(completionPercentage)
                .isFuture(isFuture)
                .upcomingActivities(upcoming)
                .allTodayActivities(dayTasks)
                .build();
    }

    @Transactional
    public WeeklyAnalyticsDto getWeeklyAnalytics(User user, LocalDate referenceDate) {
        LocalDate today = LocalDate.now(KOLKATA_ZONE);
        if (referenceDate == null) {
            referenceDate = today;
        }

        // Consistent Sunday -> Saturday week convention matching calendar grid
        LocalDate startOfWeek = referenceDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        LocalDate endOfWeek = startOfWeek.plusDays(6);

        // Ensure today's occurrences are generated without bloating future dates in DB
        if (!today.isBefore(startOfWeek) && !today.isAfter(endOfWeek)) {
            taskTrackingService.generateOccurrencesForDate(user, today);
        }

        List<TaskOccurrence> weeklyTasks = taskOccurrenceRepository
                .findByUserAndOccurrenceDateBetweenOrderByOccurrenceDateAscScheduledStartTimeAsc(user, startOfWeek, endOfWeek);
        List<Activity> activeActivities = activityRepository.findByUserAndActiveTrue(user);

        Map<LocalDate, List<TaskOccurrence>> byDate = weeklyTasks.stream()
                .collect(Collectors.groupingBy(TaskOccurrence::getOccurrenceDate));

        long totalTasks = 0;
        long eligibleTasks = 0;
        long onTimeCompletedTasks = 0;
        long lateCompletedTasks = 0;
        long pendingTasks = 0;
        long missedTasks = 0;
        long upcomingTasks = 0;

        List<WeeklyAnalyticsDto.DailyStat> dailyStats = new ArrayList<>();
        Map<String, WeeklyAnalyticsDto.CategoryStat> categoryStats = new LinkedHashMap<>();

        String mostProductiveDay = "N/A";
        String leastProductiveDay = "N/A";
        double maxRate = -1;
        double minRate = 101;
        int eligibleDayCount = 0;

        for (LocalDate d = startOfWeek; !d.isAfter(endOfWeek); d = d.plusDays(1)) {
            boolean isFuture = d.isAfter(today);
            boolean isToday = d.isEqual(today);
            String dayOfWeekFull = d.getDayOfWeek().name();
            String dayName = dayOfWeekFull.substring(0, 3);

            long dayTotal;
            long dayEligible = 0;
            long dayOnTime = 0;
            long dayLate = 0;
            long dayPending = 0;
            long dayMissed = 0;
            long dayUpcoming = 0;

            if (isFuture) {
                final LocalDate currentDay = d;
                dayUpcoming = activeActivities.stream()
                        .filter(a -> isScheduledOnDate(a, currentDay, dayOfWeekFull))
                        .count();
                dayTotal = dayUpcoming;
            } else {
                List<TaskOccurrence> dayTasks = byDate.getOrDefault(d, Collections.emptyList());
                dayTotal = dayTasks.size();
                dayEligible = dayTotal;
                for (TaskOccurrence t : dayTasks) {
                    if (t.getStatus() == TaskStatus.COMPLETED) dayOnTime++;
                    else if (t.getStatus() == TaskStatus.LATE_COMPLETED) dayLate++;
                    else if (t.getStatus() == TaskStatus.MISSED) dayMissed++;
                    else if (t.getStatus() == TaskStatus.PENDING) dayPending++;

                    String cat = (t.getActivity() != null && t.getActivity().getCategory() != null)
                            ? t.getActivity().getCategory() : "General";
                    WeeklyAnalyticsDto.CategoryStat cs = categoryStats.computeIfAbsent(cat,
                            k -> WeeklyAnalyticsDto.CategoryStat.builder().total(0).completed(0).rate(0).build());
                    cs.setTotal(cs.getTotal() + 1);
                    if (t.getStatus() == TaskStatus.COMPLETED || t.getStatus() == TaskStatus.LATE_COMPLETED) {
                        cs.setCompleted(cs.getCompleted() + 1);
                    }
                }
            }

            long dayCompletedAll = dayOnTime + dayLate;
            double dayRate = dayEligible > 0 ? round1((double) dayCompletedAll / dayEligible * 100.0) : 0.0;

            totalTasks += dayTotal;
            eligibleTasks += dayEligible;
            onTimeCompletedTasks += dayOnTime;
            lateCompletedTasks += dayLate;
            pendingTasks += dayPending;
            missedTasks += dayMissed;
            upcomingTasks += dayUpcoming;

            dailyStats.add(WeeklyAnalyticsDto.DailyStat.builder()
                    .dayOfWeek(dayName)
                    .date(d)
                    .total(dayTotal)
                    .eligible(dayEligible)
                    .completed(dayOnTime)
                    .lateCompleted(dayLate)
                    .pending(dayPending)
                    .missed(dayMissed)
                    .upcoming(dayUpcoming)
                    .rate(dayRate)
                    .isFuture(isFuture)
                    .isToday(isToday)
                    .build());

            if (dayEligible > 0) {
                eligibleDayCount++;
                String prettyDay = dayOfWeekFull.charAt(0) + dayOfWeekFull.substring(1).toLowerCase() + " (" + dayRate + "%)";
                if (dayRate > maxRate) {
                    maxRate = dayRate;
                    mostProductiveDay = prettyDay;
                }
                if (dayRate < minRate) {
                    minRate = dayRate;
                    leastProductiveDay = prettyDay;
                }
            }
        }

        if (eligibleDayCount < 2) {
            leastProductiveDay = "N/A";
        }

        categoryStats.forEach((cat, stat) -> {
            if (stat.getTotal() > 0) {
                stat.setRate(round1((double) stat.getCompleted() / stat.getTotal() * 100.0));
            }
        });

        long completedAll = onTimeCompletedTasks + lateCompletedTasks;
        double overallCompletionRate = eligibleTasks > 0 ? round1((double) completedAll / eligibleTasks * 100.0) : 0.0;

        String feedback = generatePersonalizedFeedback(overallCompletionRate, eligibleTasks, completedAll, missedTasks, mostProductiveDay, leastProductiveDay);

        return WeeklyAnalyticsDto.builder()
                .startDate(startOfWeek)
                .endDate(endOfWeek)
                .totalTasks(totalTasks)
                .eligibleTasks(eligibleTasks)
                .completedTasks(completedAll)
                .onTimeCompletedTasks(onTimeCompletedTasks)
                .lateCompletedTasks(lateCompletedTasks)
                .pendingTasks(pendingTasks)
                .missedTasks(missedTasks)
                .upcomingTasks(upcomingTasks)
                .overallCompletionRate(overallCompletionRate)
                .mostProductiveDay(mostProductiveDay)
                .leastProductiveDay(leastProductiveDay)
                .dailyStats(dailyStats)
                .categoryStats(categoryStats)
                .personalizedFeedback(feedback)
                .build();
    }

    @Transactional(readOnly = true)
    public MonthlyAnalyticsDto getMonthlyAnalytics(User user, Integer yearParam, Integer monthParam) {
        LocalDate today = LocalDate.now(KOLKATA_ZONE);
        int year = (yearParam != null && yearParam >= 2000 && yearParam <= 2100) ? yearParam : today.getYear();
        int month = (monthParam != null && monthParam >= 1 && monthParam <= 12) ? monthParam : today.getMonthValue();

        YearMonth ym = YearMonth.of(year, month);
        LocalDate startDate = ym.atDay(1);
        LocalDate endDate = ym.atEndOfMonth();
        int daysInMonth = ym.lengthOfMonth();

        List<TaskOccurrence> monthOccurrences = taskOccurrenceRepository
                .findByUserAndOccurrenceDateBetweenOrderByOccurrenceDateAscScheduledStartTimeAsc(user, startDate, endDate);
        List<Activity> activeActivities = activityRepository.findByUserAndActiveTrue(user);

        Map<LocalDate, List<TaskOccurrence>> byDate = monthOccurrences.stream()
                .collect(Collectors.groupingBy(TaskOccurrence::getOccurrenceDate));

        long totalScheduled = 0;
        long eligibleScheduled = 0;
        long completedOnTime = 0;
        long lateCompleted = 0;
        long pending = 0;
        long missed = 0;
        long upcoming = 0;
        long activeDaysWithEligible = 0;
        long consistentDays = 0;

        MonthlyAnalyticsDto.DaySummary bestDay = null;
        MonthlyAnalyticsDto.DaySummary lowestDay = null;

        List<MonthlyAnalyticsDto.DaySummary> dailySummaries = new ArrayList<>();
        Map<String, WeeklyAnalyticsDto.CategoryStat> categoryStats = new LinkedHashMap<>();

        for (int dNum = 1; dNum <= daysInMonth; dNum++) {
            LocalDate d = ym.atDay(dNum);
            boolean isFuture = d.isAfter(today);
            boolean isToday = d.isEqual(today);
            String dayOfWeekFull = d.getDayOfWeek().name();

            MonthlyAnalyticsDto.DaySummary ds = new MonthlyAnalyticsDto.DaySummary();
            ds.setDate(d);
            ds.setDayOfMonth(dNum);
            ds.setDayOfWeek(dayOfWeekFull.substring(0, 3));
            ds.setFuture(isFuture);
            ds.setToday(isToday);

            if (isFuture) {
                long scheduledUpcoming = activeActivities.stream()
                        .filter(a -> isScheduledOnDate(a, d, dayOfWeekFull))
                        .count();
                ds.setUpcoming(scheduledUpcoming);
                ds.setTotal(scheduledUpcoming);
                ds.setEligible(0);
                ds.setCompletionRate(0.0);
                upcoming += scheduledUpcoming;
                totalScheduled += scheduledUpcoming;
            } else {
                List<TaskOccurrence> dayTasks = byDate.getOrDefault(d, Collections.emptyList());
                long dOnTime = 0, dLate = 0, dPending = 0, dMissed = 0;
                for (TaskOccurrence t : dayTasks) {
                    if (t.getStatus() == TaskStatus.COMPLETED) dOnTime++;
                    else if (t.getStatus() == TaskStatus.LATE_COMPLETED) dLate++;
                    else if (t.getStatus() == TaskStatus.MISSED) dMissed++;
                    else if (t.getStatus() == TaskStatus.PENDING) dPending++;

                    String cat = (t.getActivity() != null && t.getActivity().getCategory() != null)
                            ? t.getActivity().getCategory() : "General";
                    WeeklyAnalyticsDto.CategoryStat cs = categoryStats.computeIfAbsent(cat,
                            k -> WeeklyAnalyticsDto.CategoryStat.builder().total(0).completed(0).rate(0).build());
                    cs.setTotal(cs.getTotal() + 1);
                    if (t.getStatus() == TaskStatus.COMPLETED || t.getStatus() == TaskStatus.LATE_COMPLETED) {
                        cs.setCompleted(cs.getCompleted() + 1);
                    }
                }
                long dTotal = dayTasks.size();
                long dCompletedAll = dOnTime + dLate;
                double dRate = dTotal > 0 ? round1((double) dCompletedAll / dTotal * 100.0) : 0.0;

                ds.setTotal(dTotal);
                ds.setEligible(dTotal);
                ds.setCompleted(dOnTime);
                ds.setLateCompleted(dLate);
                ds.setPending(dPending);
                ds.setMissed(dMissed);
                ds.setUpcoming(0);
                ds.setCompletionRate(dRate);

                totalScheduled += dTotal;
                eligibleScheduled += dTotal;
                completedOnTime += dOnTime;
                lateCompleted += dLate;
                pending += dPending;
                missed += dMissed;

                if (dTotal > 0) {
                    activeDaysWithEligible++;
                    if (dCompletedAll > 0) {
                        consistentDays++;
                    }
                    if (bestDay == null || dRate > bestDay.getCompletionRate()
                            || (dRate == bestDay.getCompletionRate() && dCompletedAll > (bestDay.getCompleted() + bestDay.getLateCompleted()))) {
                        bestDay = ds;
                    }
                    if (lowestDay == null || dRate < lowestDay.getCompletionRate()
                            || (dRate == lowestDay.getCompletionRate() && dMissed > lowestDay.getMissed())) {
                        lowestDay = ds;
                    }
                }
            }

            dailySummaries.add(ds);
        }

        if (activeDaysWithEligible < 2) {
            lowestDay = null;
        }

        categoryStats.forEach((cat, stat) -> {
            if (stat.getTotal() > 0) {
                stat.setRate(round1((double) stat.getCompleted() / stat.getTotal() * 100.0));
            }
        });

        long totalCompleted = completedOnTime + lateCompleted;
        double completionPct = eligibleScheduled > 0 ? round1((double) totalCompleted / eligibleScheduled * 100.0) : 0.0;
        double weightedScore = eligibleScheduled > 0
                ? round1(((completedOnTime * 1.0) + (lateCompleted * 0.8)) / eligibleScheduled * 100.0)
                : 0.0;
        double consistencyRate = activeDaysWithEligible > 0
                ? round1((double) consistentDays / activeDaysWithEligible * 100.0)
                : 0.0;

        MonthlyAnalyticsDto dto = new MonthlyAnalyticsDto();
        dto.setYear(year);
        dto.setMonth(month);
        dto.setStartDate(startDate);
        dto.setEndDate(endDate);
        dto.setDaysInMonth(daysInMonth);
        dto.setTotalScheduled(totalScheduled);
        dto.setEligibleScheduled(eligibleScheduled);
        dto.setCompletedCount(completedOnTime);
        dto.setLateCompletedCount(lateCompleted);
        dto.setTotalCompletedCount(totalCompleted);
        dto.setPendingCount(pending);
        dto.setMissedCount(missed);
        dto.setUpcomingCount(upcoming);
        dto.setCompletionPercentage(completionPct);
        dto.setWeightedProductivityScore(weightedScore);
        dto.setProductivityScoreFormula("((On-Time × 1.0) + (Late Completed × 0.8)) / Eligible Scheduled × 100");
        dto.setActiveDaysWithEligibleTasks(activeDaysWithEligible);
        dto.setConsistentDays(consistentDays);
        dto.setConsistencyRate(consistencyRate);
        dto.setBestDay(bestDay);
        dto.setLowestDay(lowestDay);
        dto.setDailySummaries(dailySummaries);
        dto.setCategoryStats(categoryStats);
        return dto;
    }

    private boolean isScheduledOnDate(Activity activity, LocalDate date, String dayOfWeek) {
        if (!activity.isActive()) return false;
        if (activity.getStartDate() != null && date.isBefore(activity.getStartDate())) return false;
        if (activity.getEndDate() != null && date.isAfter(activity.getEndDate())) return false;

        if (activity.getScheduleType() == ScheduleType.TEMPORARY) {
            return activity.getStartDate() != null && activity.getEndDate() != null
                    && !date.isBefore(activity.getStartDate()) && !date.isAfter(activity.getEndDate());
        }

        if (activity.getDaysOfWeek() == null || activity.getDaysOfWeek().isBlank()) {
            return true;
        }

        List<String> activeDays = Arrays.stream(activity.getDaysOfWeek().split(","))
                .map(String::trim)
                .map(String::toUpperCase)
                .toList();
        return activeDays.contains(dayOfWeek);
    }

    private String generatePersonalizedFeedback(double rate, long eligible, long completed, long missed, String bestDay, String worstDay) {
        if (eligible == 0) {
            return "No eligible activities yet for this week. Future scheduled activities are tracked separately so they never lower your completion rate.";
        }

        if (rate >= 85.0) {
            return "Strong consistency this week at " + rate + "% completion. Peak performance was on " + bestDay + ".";
        } else if (rate >= 65.0) {
            String base = "Solid progress: " + completed + " of " + eligible + " eligible tasks completed (" + rate + "%). Strongest day: " + bestDay + ".";
            if (!"N/A".equals(worstDay)) {
                base += " Consider lightening your load on " + worstDay + ".";
            }
            return base;
        } else if (rate >= 40.0) {
            return "Moderate completion at " + rate + "% with " + missed + " missed tasks. Adjusting time windows or reducing overload may improve consistency.";
        } else {
            return "Completion is at " + rate + "% for eligible tasks. Try prioritizing a few core daily activities to build steady momentum.";
        }
    }
}
