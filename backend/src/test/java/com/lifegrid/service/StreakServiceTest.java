package com.lifegrid.service;

import com.lifegrid.dto.DailyDensityDto;
import com.lifegrid.dto.StreakDto;
import com.lifegrid.model.Activity;
import com.lifegrid.model.TaskOccurrence;
import com.lifegrid.model.User;
import com.lifegrid.model.enums.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class StreakServiceTest {

    private StreakService streakService;
    private User testUser;
    private Activity testActivity;
    private LocalDate today;

    @BeforeEach
    void setUp() {
        streakService = new StreakService(null, null);

        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");

        testActivity = new Activity();
        testActivity.setId(1L);
        testActivity.setTitle("Reading a book");
        testActivity.setUser(testUser);

        today = LocalDate.of(2026, 11, 14);
    }

    private TaskOccurrence createOccurrence(LocalDate date, TaskStatus status) {
        return TaskOccurrence.builder()
                .user(testUser)
                .activity(testActivity)
                .occurrenceDate(date)
                .scheduledStartTime(LocalTime.of(8, 0))
                .scheduledEndTime(LocalTime.of(9, 0))
                .status(status)
                .build();
    }

    @Test
    void testEmptyOccurrences_StreakZero() {
        StreakDto dto = streakService.calculateStreaksFromOccurrences(new ArrayList<>(), today);

        assertNotNull(dto);
        assertEquals(0, dto.getCurrentStreak());
        assertEquals(0, dto.getLongestStreak());
        assertFalse(dto.isStreakActiveToday());
        assertNull(dto.getLastCompletedDate());
        assertEquals(35, dto.getHeatmapDays().size());
        assertEquals(365, dto.getYearlyDensity().size());
        assertTrue(dto.getSummaryMessage().contains("Start your streak today"));
    }

    @Test
    void testConsecutiveCompletedDays_IncrementsStreak() {
        List<TaskOccurrence> occurrences = List.of(
                createOccurrence(today.minusDays(2), TaskStatus.COMPLETED),
                createOccurrence(today.minusDays(1), TaskStatus.COMPLETED),
                createOccurrence(today, TaskStatus.COMPLETED)
        );

        StreakDto dto = streakService.calculateStreaksFromOccurrences(occurrences, today);

        assertEquals(3, dto.getCurrentStreak());
        assertEquals(3, dto.getLongestStreak());
        assertTrue(dto.isStreakActiveToday());
        assertEquals(today, dto.getLastCompletedDate());
        assertTrue(dto.getSummaryMessage().contains("3 days in a row"));
    }

    @Test
    void testPendingTodayWithYesterdayCompleted_PreservesStreak() {
        List<TaskOccurrence> occurrences = List.of(
                createOccurrence(today.minusDays(2), TaskStatus.COMPLETED),
                createOccurrence(today.minusDays(1), TaskStatus.COMPLETED),
                createOccurrence(today, TaskStatus.PENDING)
        );

        StreakDto dto = streakService.calculateStreaksFromOccurrences(occurrences, today);

        // Today is pending, so yesterday's streak of 2 is preserved
        assertEquals(2, dto.getCurrentStreak());
        assertEquals(2, dto.getLongestStreak());
        assertFalse(dto.isStreakActiveToday());
        assertEquals(today.minusDays(1), dto.getLastCompletedDate());
        assertTrue(dto.getSummaryMessage().contains("Keep the flame alive"));
    }

    @Test
    void testMissedDay_BreaksStreak() {
        List<TaskOccurrence> occurrences = List.of(
                createOccurrence(today.minusDays(4), TaskStatus.COMPLETED),
                createOccurrence(today.minusDays(3), TaskStatus.COMPLETED),
                createOccurrence(today.minusDays(2), TaskStatus.COMPLETED),
                createOccurrence(today.minusDays(1), TaskStatus.MISSED), // Missed yesterday
                createOccurrence(today, TaskStatus.PENDING)
        );

        StreakDto dto = streakService.calculateStreaksFromOccurrences(occurrences, today);

        assertEquals(0, dto.getCurrentStreak());
        assertEquals(3, dto.getLongestStreak()); // Historical longest streak was 3
        assertFalse(dto.isStreakActiveToday());
    }

    @Test
    void testLateCompleted_CountsAsCompletion() {
        List<TaskOccurrence> occurrences = List.of(
                createOccurrence(today.minusDays(1), TaskStatus.LATE_COMPLETED),
                createOccurrence(today, TaskStatus.LATE_COMPLETED)
        );

        StreakDto dto = streakService.calculateStreaksFromOccurrences(occurrences, today);

        assertEquals(2, dto.getCurrentStreak());
        assertTrue(dto.isStreakActiveToday());
    }

    @Test
    void testRestDay_WithinAllowedGap_DoesNotBreakStreak() {
        // Friday (minus 3 days) completed, Sat/Sun (minus 2, minus 1) had NO scheduled tasks, Monday (today) completed
        List<TaskOccurrence> occurrences = List.of(
                createOccurrence(today.minusDays(3), TaskStatus.COMPLETED),
                createOccurrence(today, TaskStatus.COMPLETED)
        );

        StreakDto dto = streakService.calculateStreaksFromOccurrences(occurrences, today);

        // Unbroken chain across 2 rest days with 2 actual completed days
        assertEquals(2, dto.getCurrentStreak());
        assertEquals(2, dto.getLongestStreak());
        assertTrue(dto.isStreakActiveToday());
    }

    @Test
    void testRestDay_ExceedingAllowedGap_EndsStreak() {
        // Activity completed 5 days ago, then 4 blank days with no scheduled tasks
        List<TaskOccurrence> occurrences = List.of(
                createOccurrence(today.minusDays(5), TaskStatus.COMPLETED)
        );

        StreakDto dto = streakService.calculateStreaksFromOccurrences(occurrences, today);

        // Gap exceeds 2 days, so current streak is 0
        assertEquals(0, dto.getCurrentStreak());
        assertEquals(1, dto.getLongestStreak());
    }

    @Test
    void testAllScheduledTasksMissedToday_BreaksStreakImmediately() {
        List<TaskOccurrence> occurrences = List.of(
                createOccurrence(today.minusDays(1), TaskStatus.COMPLETED),
                createOccurrence(today, TaskStatus.MISSED)
        );

        StreakDto dto = streakService.calculateStreaksFromOccurrences(occurrences, today);

        assertEquals(0, dto.getCurrentStreak());
        assertEquals(1, dto.getLongestStreak());
        assertFalse(dto.isStreakActiveToday());
    }

    @Test
    void test35DayWindow_StructureAndDensityLevels() {
        List<TaskOccurrence> occurrences = new ArrayList<>();
        // 1 completion -> level 1
        occurrences.add(createOccurrence(today.minusDays(4), TaskStatus.COMPLETED));
        // 3 completions -> level 2
        for (int i = 0; i < 3; i++) {
            occurrences.add(createOccurrence(today.minusDays(3), TaskStatus.COMPLETED));
        }
        // 5 completions -> level 3
        for (int i = 0; i < 5; i++) {
            occurrences.add(createOccurrence(today.minusDays(2), TaskStatus.COMPLETED));
        }
        // 8 completions -> level 4
        for (int i = 0; i < 8; i++) {
            occurrences.add(createOccurrence(today.minusDays(1), TaskStatus.COMPLETED));
        }

        StreakDto dto = streakService.calculateStreaksFromOccurrences(occurrences, today);

        List<DailyDensityDto> heatmap = dto.getHeatmapDays();
        assertEquals(35, heatmap.size());

        DailyDensityDto day4 = heatmap.stream().filter(d -> d.getDate().equals(today.minusDays(4))).findFirst().orElseThrow();
        assertEquals(1, day4.getDensityLevel());

        DailyDensityDto day3 = heatmap.stream().filter(d -> d.getDate().equals(today.minusDays(3))).findFirst().orElseThrow();
        assertEquals(2, day3.getDensityLevel());

        DailyDensityDto day2 = heatmap.stream().filter(d -> d.getDate().equals(today.minusDays(2))).findFirst().orElseThrow();
        assertEquals(3, day2.getDensityLevel());

        DailyDensityDto day1 = heatmap.stream().filter(d -> d.getDate().equals(today.minusDays(1))).findFirst().orElseThrow();
        assertEquals(4, day1.getDensityLevel());
    }
}
