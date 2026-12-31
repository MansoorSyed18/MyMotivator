package com.lifegrid.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class WeeklyAnalyticsDto {
    private LocalDate startDate;
    private LocalDate endDate;
    private long totalTasks;
    private long eligibleTasks;
    private long completedTasks;
    private long onTimeCompletedTasks;
    private long lateCompletedTasks;
    private long pendingTasks;
    private long missedTasks;
    private long upcomingTasks;
    private double overallCompletionRate;
    private String mostProductiveDay;
    private String leastProductiveDay;
    private List<DailyStat> dailyStats;
    private Map<String, CategoryStat> categoryStats;
    private String personalizedFeedback;

    public WeeklyAnalyticsDto() {}

    public static WeeklyAnalyticsDtoBuilder builder() {
        return new WeeklyAnalyticsDtoBuilder();
    }

    public static class WeeklyAnalyticsDtoBuilder {
        private LocalDate startDate;
        private LocalDate endDate;
        private long totalTasks;
        private long eligibleTasks;
        private long completedTasks;
        private long onTimeCompletedTasks;
        private long lateCompletedTasks;
        private long pendingTasks;
        private long missedTasks;
        private long upcomingTasks;
        private double overallCompletionRate;
        private String mostProductiveDay;
        private String leastProductiveDay;
        private List<DailyStat> dailyStats;
        private Map<String, CategoryStat> categoryStats;
        private String personalizedFeedback;

        public WeeklyAnalyticsDtoBuilder startDate(LocalDate startDate) { this.startDate = startDate; return this; }
        public WeeklyAnalyticsDtoBuilder endDate(LocalDate endDate) { this.endDate = endDate; return this; }
        public WeeklyAnalyticsDtoBuilder totalTasks(long totalTasks) { this.totalTasks = totalTasks; return this; }
        public WeeklyAnalyticsDtoBuilder eligibleTasks(long eligibleTasks) { this.eligibleTasks = eligibleTasks; return this; }
        public WeeklyAnalyticsDtoBuilder completedTasks(long completedTasks) { this.completedTasks = completedTasks; return this; }
        public WeeklyAnalyticsDtoBuilder onTimeCompletedTasks(long onTimeCompletedTasks) { this.onTimeCompletedTasks = onTimeCompletedTasks; return this; }
        public WeeklyAnalyticsDtoBuilder lateCompletedTasks(long lateCompletedTasks) { this.lateCompletedTasks = lateCompletedTasks; return this; }
        public WeeklyAnalyticsDtoBuilder pendingTasks(long pendingTasks) { this.pendingTasks = pendingTasks; return this; }
        public WeeklyAnalyticsDtoBuilder missedTasks(long missedTasks) { this.missedTasks = missedTasks; return this; }
        public WeeklyAnalyticsDtoBuilder upcomingTasks(long upcomingTasks) { this.upcomingTasks = upcomingTasks; return this; }
        public WeeklyAnalyticsDtoBuilder overallCompletionRate(double overallCompletionRate) { this.overallCompletionRate = overallCompletionRate; return this; }
        public WeeklyAnalyticsDtoBuilder mostProductiveDay(String mostProductiveDay) { this.mostProductiveDay = mostProductiveDay; return this; }
        public WeeklyAnalyticsDtoBuilder leastProductiveDay(String leastProductiveDay) { this.leastProductiveDay = leastProductiveDay; return this; }
        public WeeklyAnalyticsDtoBuilder dailyStats(List<DailyStat> dailyStats) { this.dailyStats = dailyStats; return this; }
        public WeeklyAnalyticsDtoBuilder categoryStats(Map<String, CategoryStat> categoryStats) { this.categoryStats = categoryStats; return this; }
        public WeeklyAnalyticsDtoBuilder personalizedFeedback(String personalizedFeedback) { this.personalizedFeedback = personalizedFeedback; return this; }

        public WeeklyAnalyticsDto build() {
            WeeklyAnalyticsDto d = new WeeklyAnalyticsDto();
            d.startDate = this.startDate;
            d.endDate = this.endDate;
            d.totalTasks = this.totalTasks;
            d.eligibleTasks = this.eligibleTasks;
            d.completedTasks = this.completedTasks;
            d.onTimeCompletedTasks = this.onTimeCompletedTasks;
            d.lateCompletedTasks = this.lateCompletedTasks;
            d.pendingTasks = this.pendingTasks;
            d.missedTasks = this.missedTasks;
            d.upcomingTasks = this.upcomingTasks;
            d.overallCompletionRate = this.overallCompletionRate;
            d.mostProductiveDay = this.mostProductiveDay;
            d.leastProductiveDay = this.leastProductiveDay;
            d.dailyStats = this.dailyStats;
            d.categoryStats = this.categoryStats;
            d.personalizedFeedback = this.personalizedFeedback;
            return d;
        }
    }

    public static class DailyStat {
        private String dayOfWeek;
        private LocalDate date;
        private long total;
        private long eligible;
        private long completed;
        private long lateCompleted;
        private long pending;
        private long missed;
        private long upcoming;
        private double rate;
        private boolean isFuture;
        private boolean isToday;

        public DailyStat() {}

        public static DailyStatBuilder builder() {
            return new DailyStatBuilder();
        }

        public static class DailyStatBuilder {
            private String dayOfWeek;
            private LocalDate date;
            private long total;
            private long eligible;
            private long completed;
            private long lateCompleted;
            private long pending;
            private long missed;
            private long upcoming;
            private double rate;
            private boolean isFuture;
            private boolean isToday;

            public DailyStatBuilder dayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; return this; }
            public DailyStatBuilder date(LocalDate date) { this.date = date; return this; }
            public DailyStatBuilder total(long total) { this.total = total; return this; }
            public DailyStatBuilder eligible(long eligible) { this.eligible = eligible; return this; }
            public DailyStatBuilder completed(long completed) { this.completed = completed; return this; }
            public DailyStatBuilder lateCompleted(long lateCompleted) { this.lateCompleted = lateCompleted; return this; }
            public DailyStatBuilder pending(long pending) { this.pending = pending; return this; }
            public DailyStatBuilder missed(long missed) { this.missed = missed; return this; }
            public DailyStatBuilder upcoming(long upcoming) { this.upcoming = upcoming; return this; }
            public DailyStatBuilder rate(double rate) { this.rate = rate; return this; }
            public DailyStatBuilder isFuture(boolean isFuture) { this.isFuture = isFuture; return this; }
            public DailyStatBuilder isToday(boolean isToday) { this.isToday = isToday; return this; }

            public DailyStat build() {
                DailyStat s = new DailyStat();
                s.dayOfWeek = this.dayOfWeek;
                s.date = this.date;
                s.total = this.total;
                s.eligible = this.eligible;
                s.completed = this.completed;
                s.lateCompleted = this.lateCompleted;
                s.pending = this.pending;
                s.missed = this.missed;
                s.upcoming = this.upcoming;
                s.rate = this.rate;
                s.isFuture = this.isFuture;
                s.isToday = this.isToday;
                return s;
            }
        }

        public String getDayOfWeek() { return dayOfWeek; }
        public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; }

        public LocalDate getDate() { return date; }
        public void setDate(LocalDate date) { this.date = date; }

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

        public double getRate() { return rate; }
        public void setRate(double rate) { this.rate = rate; }

        public boolean isFuture() { return isFuture; }
        public void setFuture(boolean future) { isFuture = future; }

        public boolean isToday() { return isToday; }
        public void setToday(boolean today) { isToday = today; }
    }

    public static class CategoryStat {
        private long total;
        private long completed;
        private double rate;

        public CategoryStat() {}

        public static CategoryStatBuilder builder() {
            return new CategoryStatBuilder();
        }

        public static class CategoryStatBuilder {
            private long total;
            private long completed;
            private double rate;

            public CategoryStatBuilder total(long total) { this.total = total; return this; }
            public CategoryStatBuilder completed(long completed) { this.completed = completed; return this; }
            public CategoryStatBuilder rate(double rate) { this.rate = rate; return this; }

            public CategoryStat build() {
                CategoryStat s = new CategoryStat();
                s.total = this.total;
                s.completed = this.completed;
                s.rate = this.rate;
                return s;
            }
        }

        public long getTotal() { return total; }
        public void setTotal(long total) { this.total = total; }

        public long getCompleted() { return completed; }
        public void setCompleted(long completed) { this.completed = completed; }

        public double getRate() { return rate; }
        public void setRate(double rate) { this.rate = rate; }
    }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public long getTotalTasks() { return totalTasks; }
    public void setTotalTasks(long totalTasks) { this.totalTasks = totalTasks; }

    public long getEligibleTasks() { return eligibleTasks; }
    public void setEligibleTasks(long eligibleTasks) { this.eligibleTasks = eligibleTasks; }

    public long getCompletedTasks() { return completedTasks; }
    public void setCompletedTasks(long completedTasks) { this.completedTasks = completedTasks; }

    public long getOnTimeCompletedTasks() { return onTimeCompletedTasks; }
    public void setOnTimeCompletedTasks(long onTimeCompletedTasks) { this.onTimeCompletedTasks = onTimeCompletedTasks; }

    public long getLateCompletedTasks() { return lateCompletedTasks; }
    public void setLateCompletedTasks(long lateCompletedTasks) { this.lateCompletedTasks = lateCompletedTasks; }

    public long getPendingTasks() { return pendingTasks; }
    public void setPendingTasks(long pendingTasks) { this.pendingTasks = pendingTasks; }

    public long getMissedTasks() { return missedTasks; }
    public void setMissedTasks(long missedTasks) { this.missedTasks = missedTasks; }

    public long getUpcomingTasks() { return upcomingTasks; }
    public void setUpcomingTasks(long upcomingTasks) { this.upcomingTasks = upcomingTasks; }

    public double getOverallCompletionRate() { return overallCompletionRate; }
    public void setOverallCompletionRate(double overallCompletionRate) { this.overallCompletionRate = overallCompletionRate; }

    public String getMostProductiveDay() { return mostProductiveDay; }
    public void setMostProductiveDay(String mostProductiveDay) { this.mostProductiveDay = mostProductiveDay; }

    public String getLeastProductiveDay() { return leastProductiveDay; }
    public void setLeastProductiveDay(String leastProductiveDay) { this.leastProductiveDay = leastProductiveDay; }

    public List<DailyStat> getDailyStats() { return dailyStats; }
    public void setDailyStats(List<DailyStat> dailyStats) { this.dailyStats = dailyStats; }

    public Map<String, CategoryStat> getCategoryStats() { return categoryStats; }
    public void setCategoryStats(Map<String, CategoryStat> categoryStats) { this.categoryStats = categoryStats; }

    public String getPersonalizedFeedback() { return personalizedFeedback; }
    public void setPersonalizedFeedback(String personalizedFeedback) { this.personalizedFeedback = personalizedFeedback; }
}
