package com.lifegrid.service;

import com.lifegrid.dto.MonthlyAnalyticsDto;
import com.lifegrid.dto.WeeklyAnalyticsDto;
import com.lifegrid.model.Activity;
import com.lifegrid.model.TaskOccurrence;
import com.lifegrid.model.User;
import com.lifegrid.model.enums.Priority;
import com.lifegrid.model.enums.ScheduleType;
import com.lifegrid.model.enums.TaskStatus;
import com.lifegrid.repository.ActivityRepository;
import com.lifegrid.repository.TaskOccurrenceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class AnalyticsServiceTest {

    private final AtomicReference<List<TaskOccurrence>> occurrencesRef = new AtomicReference<>(List.of());
    private final AtomicReference<List<Activity>> activitiesRef = new AtomicReference<>(List.of());

    private AnalyticsService analyticsService;

    @BeforeEach
    void setUp() {
        TaskOccurrenceRepository taskRepo = (TaskOccurrenceRepository) Proxy.newProxyInstance(
                TaskOccurrenceRepository.class.getClassLoader(),
                new Class<?>[]{TaskOccurrenceRepository.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("findByUserAndOccurrenceDateBetweenOrderByOccurrenceDateAscScheduledStartTimeAsc".equals(name)) {
                        return occurrencesRef.get();
                    }
                    if ("existsByUserAndActivityAndOccurrenceDate".equals(name)) {
                        return true;
                    }
                    return null;
                }
        );

        ActivityRepository actRepo = (ActivityRepository) Proxy.newProxyInstance(
                ActivityRepository.class.getClassLoader(),
                new Class<?>[]{ActivityRepository.class},
                (proxy, method, args) -> {
                    if ("findByUserAndActiveTrue".equals(method.getName())) {
                        return activitiesRef.get();
                    }
                    return List.of();
                }
        );

        TaskTrackingService trackingService = new TaskTrackingService(taskRepo, actRepo, null);
        analyticsService = new AnalyticsService(taskRepo, actRepo, trackingService);
    }

    @Test
    void leapYearFebruaryHas29DaysAndNonLeapHas28() {
        User user = new User();
        user.setId(1L);
        occurrencesRef.set(List.of());
        activitiesRef.set(List.of());

        MonthlyAnalyticsDto feb2024 = analyticsService.getMonthlyAnalytics(user, 2024, 2);
        assertEquals(29, feb2024.getDaysInMonth());
        assertEquals(29, feb2024.getDailySummaries().size());
        assertEquals(LocalDate.of(2024, 2, 29), feb2024.getEndDate());

        MonthlyAnalyticsDto feb2026 = analyticsService.getMonthlyAnalytics(user, 2026, 2);
        assertEquals(28, feb2026.getDaysInMonth());
        assertEquals(28, feb2026.getDailySummaries().size());

        MonthlyAnalyticsDto apr2026 = analyticsService.getMonthlyAnalytics(user, 2026, 4);
        assertEquals(30, apr2026.getDaysInMonth());

        MonthlyAnalyticsDto dec2026 = analyticsService.getMonthlyAnalytics(user, 2026, 12);
        assertEquals(31, dec2026.getDaysInMonth());
    }

    @Test
    void monthlyCompletionRateExcludesFutureActivitiesAndComputesWeightedScore() {
        User user = new User();
        user.setId(1L);

        Activity act = Activity.builder()
                .id(10L)
                .user(user)
                .title("Deep Work")
                .category("Work")
                .priority(Priority.HIGH)
                .scheduleType(ScheduleType.FIXED_WEEKLY)
                .daysOfWeek("MONDAY,TUESDAY,WEDNESDAY,THURSDAY,FRIDAY,SATURDAY,SUNDAY")
                .startTime(LocalTime.of(9, 0))
                .endTime(LocalTime.of(10, 0))
                .active(true)
                .build();

        LocalDate d1 = LocalDate.of(2026, 1, 5);
        LocalDate d2 = LocalDate.of(2026, 1, 6);
        TaskOccurrence t1 = TaskOccurrence.builder().id(1L).user(user).activity(act).occurrenceDate(d1).scheduledStartTime(LocalTime.of(9, 0)).scheduledEndTime(LocalTime.of(10, 0)).status(TaskStatus.COMPLETED).build();
        TaskOccurrence t2 = TaskOccurrence.builder().id(2L).user(user).activity(act).occurrenceDate(d1).scheduledStartTime(LocalTime.of(11, 0)).scheduledEndTime(LocalTime.of(12, 0)).status(TaskStatus.LATE_COMPLETED).build();
        TaskOccurrence t3 = TaskOccurrence.builder().id(3L).user(user).activity(act).occurrenceDate(d2).scheduledStartTime(LocalTime.of(9, 0)).scheduledEndTime(LocalTime.of(10, 0)).status(TaskStatus.MISSED).build();
        TaskOccurrence t4 = TaskOccurrence.builder().id(4L).user(user).activity(act).occurrenceDate(d2).scheduledStartTime(LocalTime.of(11, 0)).scheduledEndTime(LocalTime.of(12, 0)).status(TaskStatus.COMPLETED).build();

        occurrencesRef.set(List.of(t1, t2, t3, t4));
        activitiesRef.set(List.of(act));

        MonthlyAnalyticsDto res = analyticsService.getMonthlyAnalytics(user, 2026, 1);
        assertEquals(4, res.getEligibleScheduled());
        assertEquals(2, res.getCompletedCount());
        assertEquals(1, res.getLateCompletedCount());
        assertEquals(3, res.getTotalCompletedCount());
        assertEquals(1, res.getMissedCount());
        assertEquals(75.0, res.getCompletionPercentage());
        assertEquals(70.0, res.getWeightedProductivityScore());
        assertNotNull(res.getBestDay());
        assertEquals(d1, res.getBestDay().getDate());
        assertEquals(100.0, res.getBestDay().getCompletionRate());
        assertNotNull(res.getLowestDay());
        assertEquals(d2, res.getLowestDay().getDate());
        assertEquals(50.0, res.getLowestDay().getCompletionRate());
    }

    @Test
    void futureMonthDoesNotCountTasksAsMissedOrReduceRate() {
        User user = new User();
        user.setId(1L);
        Activity act = Activity.builder()
                .id(11L)
                .user(user)
                .title("Future Study")
                .scheduleType(ScheduleType.FIXED_WEEKLY)
                .daysOfWeek("MONDAY,TUESDAY,WEDNESDAY,THURSDAY,FRIDAY,SATURDAY,SUNDAY")
                .startTime(LocalTime.of(18, 0))
                .endTime(LocalTime.of(19, 0))
                .active(true)
                .build();

        occurrencesRef.set(List.of());
        activitiesRef.set(List.of(act));

        MonthlyAnalyticsDto future = analyticsService.getMonthlyAnalytics(user, 2030, 5);
        assertEquals(0, future.getEligibleScheduled());
        assertEquals(0, future.getMissedCount());
        assertEquals(31, future.getUpcomingCount());
        assertEquals(0.0, future.getCompletionPercentage());
    }

    @Test
    void weeklyAnalyticsUsesSundayToSaturdayWeek() {
        User user = new User();
        user.setId(1L);
        occurrencesRef.set(List.of());
        activitiesRef.set(List.of());

        WeeklyAnalyticsDto wk = analyticsService.getWeeklyAnalytics(user, LocalDate.of(2026, 12, 31));
        assertEquals(LocalDate.of(2026, 12, 27), wk.getStartDate());
        assertEquals(LocalDate.of(2027, 1, 2), wk.getEndDate());
        assertEquals(7, wk.getDailyStats().size());
        assertEquals("SUN", wk.getDailyStats().get(0).getDayOfWeek());
        assertEquals("SAT", wk.getDailyStats().get(6).getDayOfWeek());
    }
}
