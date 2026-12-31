package com.lifegrid.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class MonthlyAnalyticsDto {
    private int year;
    private int month;
    private LocalDate startDate;
    private LocalDate endDate;
    private int daysInMonth;
    private long totalScheduled;
    private long eligibleScheduled;
    private long completedCount;
    private long lateCompletedCount;
    private long totalCompletedCount;
    private long pendingCount;
    private long missedCount;
    private long upcomingCount;
    private double completionPercentage;
    private double weightedProductivityScore;
    private String productivityScoreFormula;
    private long activeDaysWithEligibleTasks;
    private long consistentDays;
    private double consistencyRate;
    private DaySummary bestDay;
    private DaySummary lowestDay;
    private List<DaySummary> dailySummaries;
    private Map<String, WeeklyAnalyticsDto.CategoryStat> categoryStats;

    public static class DaySummary {
        private LocalDate date;
        private int dayOfMonth;
        private String dayOfWeek;
        private long total;
        private long eligible;
        private long completed;
        private long lateCompleted;
        private long pending;
        private long missed;
        private long upcoming;
        private double completionRate;
        private boolean isFuture;
        private boolean isToday;

        public LocalDate getDate() { return date; }
        public void setDate(LocalDate date) { this.date = date; }

        public int getDayOfMonth() { return dayOfMonth; }
        public void setDayOfMonth(int dayOfMonth) { this.dayOfMonth = dayOfMonth; }

        public String getDayOfWeek() { return dayOfWeek; }
        public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; }

        public long getTotal() { return total; }
        public void setTotal(long total) { this.total = total; }

        public long getEligible() { return eligible; }
        public void setEligible(long eligible) { this.eligible = eligible; }

        public long getCompleted() { return completed; }
        public void setCompleted(long completed) { this.completed = completed; }

        public long getLateCompleted() { return lateCompleted; }
        public void setLateCompleted(long lateCompleted) { this.lateCompleted = lateCompleted; }

        public long getPending() { return pending; }
        public void setPending(long pending) { this.pending = pending; }

        public long getMissed() { return missed; }
        public void setMissed(long missed) { this.missed = missed; }

        public long getUpcoming() { return upcoming; }
        public void setUpcoming(long upcoming) { this.upcoming = upcoming; }

        public double getCompletionRate() { return completionRate; }
        public void setCompletionRate(double completionRate) { this.completionRate = completionRate; }

        public boolean isFuture() { return isFuture; }
        public void setFuture(boolean future) { isFuture = future; }

        public boolean isToday() { return isToday; }
        public void setToday(boolean today) { isToday = today; }
    }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public int getDaysInMonth() { return daysInMonth; }
    public void setDaysInMonth(int daysInMonth) { this.daysInMonth = daysInMonth; }

    public long getTotalScheduled() { return totalScheduled; }
    public void setTotalScheduled(long totalScheduled) { this.totalScheduled = totalScheduled; }

    public long getEligibleScheduled() { return eligibleScheduled; }
    public void setEligibleScheduled(long eligibleScheduled) { this.eligibleScheduled = eligibleScheduled; }

    public long getCompletedCount() { return completedCount; }
    public void setCompletedCount(long completedCount) { this.completedCount = completedCount; }

    public long getLateCompletedCount() { return lateCompletedCount; }
    public void setLateCompletedCount(long lateCompletedCount) { this.lateCompletedCount = lateCompletedCount; }

    public long getTotalCompletedCount() { return totalCompletedCount; }
    public void setTotalCompletedCount(long totalCompletedCount) { this.totalCompletedCount = totalCompletedCount; }

    public long getPendingCount() { return pendingCount; }
    public void setPendingCount(long pendingCount) { this.pendingCount = pendingCount; }

    public long getMissedCount() { return missedCount; }
    public void setMissedCount(long missedCount) { this.missedCount = missedCount; }

    public long getUpcomingCount() { return upcomingCount; }
    public void setUpcomingCount(long upcomingCount) { this.upcomingCount = upcomingCount; }

    public double getCompletionPercentage() { return completionPercentage; }
    public void setCompletionPercentage(double completionPercentage) { this.completionPercentage = completionPercentage; }

    public double getWeightedProductivityScore() { return weightedProductivityScore; }
    public void setWeightedProductivityScore(double weightedProductivityScore) { this.weightedProductivityScore = weightedProductivityScore; }

    public String getProductivityScoreFormula() { return productivityScoreFormula; }
    public void setProductivityScoreFormula(String productivityScoreFormula) { this.productivityScoreFormula = productivityScoreFormula; }

    public long getActiveDaysWithEligibleTasks() { return activeDaysWithEligibleTasks; }
    public void setActiveDaysWithEligibleTasks(long activeDaysWithEligibleTasks) { this.activeDaysWithEligibleTasks = activeDaysWithEligibleTasks; }

    public long getConsistentDays() { return consistentDays; }
    public void setConsistentDays(long consistentDays) { this.consistentDays = consistentDays; }

    public double getConsistencyRate() { return consistencyRate; }
    public void setConsistencyRate(double consistencyRate) { this.consistencyRate = consistencyRate; }

    public DaySummary getBestDay() { return bestDay; }
    public void setBestDay(DaySummary bestDay) { this.bestDay = bestDay; }

    public DaySummary getLowestDay() { return lowestDay; }
    public void setLowestDay(DaySummary lowestDay) { this.lowestDay = lowestDay; }

    public List<DaySummary> getDailySummaries() { return dailySummaries; }
    public void setDailySummaries(List<DaySummary> dailySummaries) { this.dailySummaries = dailySummaries; }

    public Map<String, WeeklyAnalyticsDto.CategoryStat> getCategoryStats() { return categoryStats; }
    public void setCategoryStats(Map<String, WeeklyAnalyticsDto.CategoryStat> categoryStats) { this.categoryStats = categoryStats; }
}
