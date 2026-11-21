package com.lifegrid.service;

import com.lifegrid.dto.*;
import com.lifegrid.model.Activity;
import com.lifegrid.model.MoodEnergyLog;
import com.lifegrid.model.TaskOccurrence;
import com.lifegrid.model.User;
import com.lifegrid.model.enums.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ProductivityIntelligenceServiceTest {

    private ProductivityIntelligenceService service;
    private User testUser;
    private Activity testActivity;
    private LocalDate monday;
    private LocalDate sunday;

    @BeforeEach
    void setUp() {
        service = new ProductivityIntelligenceService(null, null, null, null);

        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");

        testActivity = new Activity();
        testActivity.setId(1L);
        testActivity.setTitle("Deep Work");
        testActivity.setUser(testUser);

        monday = LocalDate.of(2026, 11, 16);
        sunday = LocalDate.of(2026, 11, 22);
    }

    private TaskOccurrence createTask(LocalDate date, LocalTime startTime, TaskStatus status) {
        return TaskOccurrence.builder()
                .user(testUser)
                .activity(testActivity)
                .occurrenceDate(date)
                .scheduledStartTime(startTime)
                .scheduledEndTime(startTime.plusHours(1))
                .status(status)
                .build();
    }

    @Test
    void testProductivityPercentageCalculations() {
        List<TaskOccurrence> tasks = List.of(
                createTask(monday, LocalTime.of(8, 0), TaskStatus.COMPLETED),
                createTask(monday, LocalTime.of(10, 0), TaskStatus.COMPLETED),
                createTask(monday, LocalTime.of(14, 0), TaskStatus.MISSED),
                createTask(monday, LocalTime.of(18, 0), TaskStatus.PENDING)
        );

        ProductivityIntelligenceDto dto = service.calculateProductivityIntelligence(
                "WEEKLY", monday, sunday, tasks, Collections.emptyList(), Collections.emptyList(), new StreakDto(), monday);

        assertNotNull(dto);
        assertEquals(4, dto.getTotalScheduled());
        assertEquals(2, dto.getTotalCompleted());
        assertEquals(1, dto.getTotalMissed());
        assertEquals(1, dto.getTotalPending());
        // 2 / 4 = 50.0%
        assertEquals(50.0, dto.getOverallCompletionRate());
    }

    @Test
    void testMorningAfternoonEveningComparisons() {
        List<TaskOccurrence> tasks = List.of(
                // 2 morning tasks: 2 completed (100%)
                createTask(monday, LocalTime.of(7, 0), TaskStatus.COMPLETED),
                createTask(monday, LocalTime.of(9, 30), TaskStatus.COMPLETED),
                // 2 afternoon tasks: 1 completed, 1 missed (50%)
                createTask(monday, LocalTime.of(13, 0), TaskStatus.COMPLETED),
                createTask(monday, LocalTime.of(15, 0), TaskStatus.MISSED),
                // 2 evening tasks: 0 completed, 2 missed (0%)
                createTask(monday, LocalTime.of(18, 0), TaskStatus.MISSED),
                createTask(monday, LocalTime.of(20, 0), TaskStatus.MISSED)
        );

        ProductivityIntelligenceDto dto = service.calculateProductivityIntelligence(
                "WEEKLY", monday, sunday, tasks, Collections.emptyList(), Collections.emptyList(), new StreakDto(), monday);

        List<TimeWindowProductivityDto> windows = dto.getTimeWindows();
        assertEquals(3, windows.size());

        TimeWindowProductivityDto morning = windows.stream().filter(w -> w.getWindowName().equals("Morning")).findFirst().orElseThrow();
        TimeWindowProductivityDto afternoon = windows.stream().filter(w -> w.getWindowName().equals("Afternoon")).findFirst().orElseThrow();
        TimeWindowProductivityDto evening = windows.stream().filter(w -> w.getWindowName().equals("Evening")).findFirst().orElseThrow();

        assertEquals(100.0, morning.getCompletionRate());
        assertEquals(50.0, afternoon.getCompletionRate());
        assertEquals(0.0, evening.getCompletionRate());

        assertEquals("Morning", dto.getBestTimePeriod());
        assertEquals("Evening", dto.getLowestTimePeriod());
        assertTrue(morning.isBest());
        assertTrue(evening.isLowest());
    }

    @Test
    void testMoodAndEnergyCorrelation_ObservedAssociation() {
        LocalDate tuesday = monday.plusDays(1);

        // Monday: 100% completion (high)
        List<TaskOccurrence> tasks = new ArrayList<>();
        tasks.add(createTask(monday, LocalTime.of(8, 0), TaskStatus.COMPLETED));
        tasks.add(createTask(monday, LocalTime.of(10, 0), TaskStatus.COMPLETED));

        // Tuesday: 0% completion (low)
        tasks.add(createTask(tuesday, LocalTime.of(8, 0), TaskStatus.MISSED));
        tasks.add(createTask(tuesday, LocalTime.of(10, 0), TaskStatus.MISSED));

        // Mood logs: Monday (Mood 9, Energy 8), Tuesday (Mood 5, Energy 4)
        List<MoodEnergyLog> moodLogs = List.of(
                MoodEnergyLog.builder().user(testUser).logDate(monday).moodScore(9).energyScore(8).build(),
                MoodEnergyLog.builder().user(testUser).logDate(tuesday).moodScore(5).energyScore(4).build()
        );

        ProductivityIntelligenceDto dto = service.calculateProductivityIntelligence(
                "WEEKLY", monday, sunday, tasks, Collections.emptyList(), moodLogs, new StreakDto(), monday);

        MoodEnergyCorrelationDto corr = dto.getMoodEnergyCorrelation();
        assertNotNull(corr);
        assertTrue(corr.isHasSufficientMoodData());
        assertEquals(9.0, corr.getAvgMoodHighProductivityDays());
        assertEquals(5.0, corr.getAvgMoodLowProductivityDays());
        assertEquals(8.0, corr.getAvgEnergyHighProductivityDays());
        assertEquals(4.0, corr.getAvgEnergyLowProductivityDays());
        assertTrue(corr.getCorrelationInsight().contains("energy averaged 8.0/10"));
    }

    @Test
    void testPreviousPeriodComparison_ImprovedAndDeclined() {
        // Previous period tasks: 2 scheduled, 1 completed (50%)
        List<TaskOccurrence> prevTasks = List.of(
                createTask(monday.minusWeeks(1), LocalTime.of(9, 0), TaskStatus.COMPLETED),
                createTask(monday.minusWeeks(1), LocalTime.of(11, 0), TaskStatus.MISSED)
        );

        // Current period tasks: 4 scheduled, 3 completed (75%)
        List<TaskOccurrence> currentTasks = List.of(
                createTask(monday, LocalTime.of(8, 0), TaskStatus.COMPLETED),
                createTask(monday, LocalTime.of(10, 0), TaskStatus.COMPLETED),
                createTask(monday, LocalTime.of(12, 0), TaskStatus.COMPLETED),
                createTask(monday, LocalTime.of(14, 0), TaskStatus.MISSED)
        );

        ProductivityIntelligenceDto dto = service.calculateProductivityIntelligence(
                "WEEKLY", monday, sunday, currentTasks, prevTasks, Collections.emptyList(), new StreakDto(), monday);

        ConsistencyAnalysisDto consistency = dto.getConsistency();
        assertEquals(75.0, consistency.getPeriodConsistencyRate());
        assertEquals(50.0, consistency.getPreviousPeriodConsistencyRate());
        assertEquals(25.0, consistency.getChangePercentage());
        assertEquals("IMPROVED", consistency.getTrendDirection());

        // Verify improvement insight generated
        boolean hasImprovementInsight = dto.getInsights().stream()
                .anyMatch(i -> i.getId().equals("TREND_IMPROVED"));
        assertTrue(hasImprovementInsight);
    }

    @Test
    void testEmptyAnalyticsHandling_ZeroDivisionPrevented() {
        ProductivityIntelligenceDto dto = service.calculateProductivityIntelligence(
                "WEEKLY", monday, sunday, Collections.emptyList(), Collections.emptyList(), Collections.emptyList(), new StreakDto(), monday);

        assertNotNull(dto);
        assertEquals(0, dto.getTotalScheduled());
        assertEquals(0.0, dto.getOverallCompletionRate());
        assertFalse(dto.isHasEnoughData());
        assertEquals("Balanced / Insufficient Data", dto.getBestTimePeriod());
        assertFalse(dto.getInsights().isEmpty());
        assertEquals("NO_SCHEDULED_ACTIVITIES", dto.getInsights().get(0).getId());
    }

    @Test
    void testInsufficientMoodDataHandling() {
        // Only 1 task and 0 mood logs
        List<TaskOccurrence> tasks = List.of(
                createTask(monday, LocalTime.of(9, 0), TaskStatus.COMPLETED)
        );

        ProductivityIntelligenceDto dto = service.calculateProductivityIntelligence(
                "WEEKLY", monday, sunday, tasks, Collections.emptyList(), Collections.emptyList(), new StreakDto(), monday);

        assertFalse(dto.getMoodEnergyCorrelation().isHasSufficientMoodData());
        assertTrue(dto.getMoodEnergyCorrelation().getCorrelationInsight().contains("Log your mood and energy daily"));
    }

    @Test
    void testStreakMomentumInsight() {
        List<TaskOccurrence> tasks = List.of(
                createTask(monday, LocalTime.of(8, 0), TaskStatus.COMPLETED),
                createTask(monday, LocalTime.of(10, 0), TaskStatus.COMPLETED),
                createTask(monday, LocalTime.of(14, 0), TaskStatus.COMPLETED)
        );

        StreakDto streakDto = StreakDto.builder().currentStreak(5).longestStreak(7).build();

        ProductivityIntelligenceDto dto = service.calculateProductivityIntelligence(
                "WEEKLY", monday, sunday, tasks, Collections.emptyList(), Collections.emptyList(), streakDto, monday);

        boolean hasStreakInsight = dto.getInsights().stream()
                .anyMatch(i -> i.getId().equals("STREAK_MOMENTUM"));
        assertTrue(hasStreakInsight);
        assertEquals(5, dto.getConsistency().getCurrentStreak());
    }
}
