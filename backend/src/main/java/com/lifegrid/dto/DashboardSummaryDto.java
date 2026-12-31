package com.lifegrid.dto;

import java.time.LocalDate;
import java.util.List;

public class DashboardSummaryDto {
    private LocalDate date;
    private long totalActivities;
    private long eligibleActivities;
    private long completedActivities;
    private long lateCompletedActivities;
    private long pendingActivities;
    private long missedActivities;
    private long upcomingCount;
    private double completionPercentage;
    private boolean isFuture;
    private List<TaskOccurrenceDto> upcomingActivities;
    private List<TaskOccurrenceDto> allTodayActivities;

    public DashboardSummaryDto() {}

    public static DashboardSummaryDtoBuilder builder() {
        return new DashboardSummaryDtoBuilder();
    }

    public static class DashboardSummaryDtoBuilder {
        private LocalDate date;
        private long totalActivities;
        private long eligibleActivities;
        private long completedActivities;
        private long lateCompletedActivities;
        private long pendingActivities;
        private long missedActivities;
        private long upcomingCount;
        private double completionPercentage;
        private boolean isFuture;
        private List<TaskOccurrenceDto> upcomingActivities;
        private List<TaskOccurrenceDto> allTodayActivities;

        public DashboardSummaryDtoBuilder date(LocalDate date) { this.date = date; return this; }
        public DashboardSummaryDtoBuilder totalActivities(long totalActivities) { this.totalActivities = totalActivities; return this; }
        public DashboardSummaryDtoBuilder eligibleActivities(long eligibleActivities) { this.eligibleActivities = eligibleActivities; return this; }
        public DashboardSummaryDtoBuilder completedActivities(long completedActivities) { this.completedActivities = completedActivities; return this; }
        public DashboardSummaryDtoBuilder lateCompletedActivities(long lateCompletedActivities) { this.lateCompletedActivities = lateCompletedActivities; return this; }
        public DashboardSummaryDtoBuilder pendingActivities(long pendingActivities) { this.pendingActivities = pendingActivities; return this; }
        public DashboardSummaryDtoBuilder missedActivities(long missedActivities) { this.missedActivities = missedActivities; return this; }
        public DashboardSummaryDtoBuilder upcomingCount(long upcomingCount) { this.upcomingCount = upcomingCount; return this; }
        public DashboardSummaryDtoBuilder completionPercentage(double completionPercentage) { this.completionPercentage = completionPercentage; return this; }
        public DashboardSummaryDtoBuilder isFuture(boolean isFuture) { this.isFuture = isFuture; return this; }
        public DashboardSummaryDtoBuilder upcomingActivities(List<TaskOccurrenceDto> upcomingActivities) { this.upcomingActivities = upcomingActivities; return this; }
        public DashboardSummaryDtoBuilder allTodayActivities(List<TaskOccurrenceDto> allTodayActivities) { this.allTodayActivities = allTodayActivities; return this; }

        public DashboardSummaryDto build() {
            DashboardSummaryDto d = new DashboardSummaryDto();
            d.date = this.date;
            d.totalActivities = this.totalActivities;
            d.eligibleActivities = this.eligibleActivities;
            d.completedActivities = this.completedActivities;
            d.lateCompletedActivities = this.lateCompletedActivities;
            d.pendingActivities = this.pendingActivities;
            d.missedActivities = this.missedActivities;
            d.upcomingCount = this.upcomingCount;
            d.completionPercentage = this.completionPercentage;
            d.isFuture = this.isFuture;
            d.upcomingActivities = this.upcomingActivities;
            d.allTodayActivities = this.allTodayActivities;
            return d;
        }
    }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public long getTotalActivities() { return totalActivities; }
    public void setTotalActivities(long totalActivities) { this.totalActivities = totalActivities; }

    public long getEligibleActivities() { return eligibleActivities; }
    public void setEligibleActivities(long eligibleActivities) { this.eligibleActivities = eligibleActivities; }

    public long getCompletedActivities() { return completedActivities; }
    public void setCompletedActivities(long completedActivities) { this.completedActivities = completedActivities; }

    public long getLateCompletedActivities() { return lateCompletedActivities; }
    public void setLateCompletedActivities(long lateCompletedActivities) { this.lateCompletedActivities = lateCompletedActivities; }

    public long getPendingActivities() { return pendingActivities; }
    public void setPendingActivities(long pendingActivities) { this.pendingActivities = pendingActivities; }

    public long getMissedActivities() { return missedActivities; }
    public void setMissedActivities(long missedActivities) { this.missedActivities = missedActivities; }

    public long getUpcomingCount() { return upcomingCount; }
    public void setUpcomingCount(long upcomingCount) { this.upcomingCount = upcomingCount; }

    public double getCompletionPercentage() { return completionPercentage; }
    public void setCompletionPercentage(double completionPercentage) { this.completionPercentage = completionPercentage; }

    public boolean isFuture() { return isFuture; }
    public void setFuture(boolean future) { isFuture = future; }

    public List<TaskOccurrenceDto> getUpcomingActivities() { return upcomingActivities; }
    public void setUpcomingActivities(List<TaskOccurrenceDto> upcomingActivities) { this.upcomingActivities = upcomingActivities; }

    public List<TaskOccurrenceDto> getAllTodayActivities() { return allTodayActivities; }
    public void setAllTodayActivities(List<TaskOccurrenceDto> allTodayActivities) { this.allTodayActivities = allTodayActivities; }
}
