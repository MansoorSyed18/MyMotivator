package com.lifegrid.dto;

import java.time.LocalDate;
import java.util.List;

public class StreakDto {

    private int currentStreak;
    private int longestStreak;
    private boolean streakActiveToday;
    private LocalDate lastCompletedDate;
    private String summaryMessage;
    private List<DailyDensityDto> heatmapDays; // 35-day matrix
    private List<DailyDensityDto> yearlyDensity; // 365-day array
    private long totalCompletedTasks;
    private long totalScheduledTasks;

    public StreakDto() {}

    public StreakDto(int currentStreak, int longestStreak, boolean streakActiveToday,
                     LocalDate lastCompletedDate, String summaryMessage,
                     List<DailyDensityDto> heatmapDays, List<DailyDensityDto> yearlyDensity,
                     long totalCompletedTasks, long totalScheduledTasks) {
        this.currentStreak = currentStreak;
        this.longestStreak = longestStreak;
        this.streakActiveToday = streakActiveToday;
        this.lastCompletedDate = lastCompletedDate;
        this.summaryMessage = summaryMessage;
        this.heatmapDays = heatmapDays;
        this.yearlyDensity = yearlyDensity;
        this.totalCompletedTasks = totalCompletedTasks;
        this.totalScheduledTasks = totalScheduledTasks;
    }

    public static StreakDtoBuilder builder() {
        return new StreakDtoBuilder();
    }

    public int getCurrentStreak() {
        return currentStreak;
    }

    public void setCurrentStreak(int currentStreak) {
        this.currentStreak = currentStreak;
    }

    public int getLongestStreak() {
        return longestStreak;
    }

    public void setLongestStreak(int longestStreak) {
        this.longestStreak = longestStreak;
    }

    public boolean isStreakActiveToday() {
        return streakActiveToday;
    }

    public void setStreakActiveToday(boolean streakActiveToday) {
        this.streakActiveToday = streakActiveToday;
    }

    public LocalDate getLastCompletedDate() {
        return lastCompletedDate;
    }

    public void setLastCompletedDate(LocalDate lastCompletedDate) {
        this.lastCompletedDate = lastCompletedDate;
    }

    public String getSummaryMessage() {
        return summaryMessage;
    }

    public void setSummaryMessage(String summaryMessage) {
        this.summaryMessage = summaryMessage;
    }

    public List<DailyDensityDto> getHeatmapDays() {
        return heatmapDays;
    }

    public void setHeatmapDays(List<DailyDensityDto> heatmapDays) {
        this.heatmapDays = heatmapDays;
    }

    public List<DailyDensityDto> getYearlyDensity() {
        return yearlyDensity;
    }

    public void setYearlyDensity(List<DailyDensityDto> yearlyDensity) {
        this.yearlyDensity = yearlyDensity;
    }

    public long getTotalCompletedTasks() {
        return totalCompletedTasks;
    }

    public void setTotalCompletedTasks(long totalCompletedTasks) {
        this.totalCompletedTasks = totalCompletedTasks;
    }

    public long getTotalScheduledTasks() {
        return totalScheduledTasks;
    }

    public void setTotalScheduledTasks(long totalScheduledTasks) {
        this.totalScheduledTasks = totalScheduledTasks;
    }

    public static class StreakDtoBuilder {
        private int currentStreak;
        private int longestStreak;
        private boolean streakActiveToday;
        private LocalDate lastCompletedDate;
        private String summaryMessage;
        private List<DailyDensityDto> heatmapDays;
        private List<DailyDensityDto> yearlyDensity;
        private long totalCompletedTasks;
        private long totalScheduledTasks;

        public StreakDtoBuilder currentStreak(int currentStreak) {
            this.currentStreak = currentStreak;
            return this;
        }

        public StreakDtoBuilder longestStreak(int longestStreak) {
            this.longestStreak = longestStreak;
            return this;
        }

        public StreakDtoBuilder streakActiveToday(boolean streakActiveToday) {
            this.streakActiveToday = streakActiveToday;
            return this;
        }

        public StreakDtoBuilder lastCompletedDate(LocalDate lastCompletedDate) {
            this.lastCompletedDate = lastCompletedDate;
            return this;
        }

        public StreakDtoBuilder summaryMessage(String summaryMessage) {
            this.summaryMessage = summaryMessage;
            return this;
        }

        public StreakDtoBuilder heatmapDays(List<DailyDensityDto> heatmapDays) {
            this.heatmapDays = heatmapDays;
            return this;
        }

        public StreakDtoBuilder yearlyDensity(List<DailyDensityDto> yearlyDensity) {
            this.yearlyDensity = yearlyDensity;
            return this;
        }

        public StreakDtoBuilder totalCompletedTasks(long totalCompletedTasks) {
            this.totalCompletedTasks = totalCompletedTasks;
            return this;
        }

        public StreakDtoBuilder totalScheduledTasks(long totalScheduledTasks) {
            this.totalScheduledTasks = totalScheduledTasks;
            return this;
        }

        public StreakDto build() {
            return new StreakDto(currentStreak, longestStreak, streakActiveToday, lastCompletedDate,
                    summaryMessage, heatmapDays, yearlyDensity, totalCompletedTasks, totalScheduledTasks);
        }
    }
}
