package com.lifegrid.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class WeeklyAnalyticsDto {
    private LocalDate startDate;
    private LocalDate endDate;
    private long totalTasks;
    private long completedTasks;
    private long missedTasks;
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
        private long completedTasks;
        private long missedTasks;
        private double overallCompletionRate;
        private String mostProductiveDay;
        private String leastProductiveDay;
        private List<DailyStat> dailyStats;
        private Map<String, CategoryStat> categoryStats;
        private String personalizedFeedback;

        public WeeklyAnalyticsDtoBuilder startDate(LocalDate startDate) { this.startDate = startDate; return this; }
        public WeeklyAnalyticsDtoBuilder endDate(LocalDate endDate) { this.endDate = endDate; return this; }
        public WeeklyAnalyticsDtoBuilder totalTasks(long totalTasks) { this.totalTasks = totalTasks; return this; }
        public WeeklyAnalyticsDtoBuilder completedTasks(long completedTasks) { this.completedTasks = completedTasks; return this; }
        public WeeklyAnalyticsDtoBuilder missedTasks(long missedTasks) { this.missedTasks = missedTasks; return this; }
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
            d.completedTasks = this.completedTasks;
            d.missedTasks = this.missedTasks;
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
        private long completed;
        private long missed;
        private double rate;

        public DailyStat() {}

        public static DailyStatBuilder builder() {
            return new DailyStatBuilder();
        }

        public static class DailyStatBuilder {
            private String dayOfWeek;
            private LocalDate date;
            private long total;
            private long completed;
            private long missed;
            private double rate;

            public DailyStatBuilder dayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; return this; }
            public DailyStatBuilder date(LocalDate date) { this.date = date; return this; }
            public DailyStatBuilder total(long total) { this.total = total; return this; }
            public DailyStatBuilder completed(long completed) { this.completed = completed; return this; }
            public DailyStatBuilder missed(long missed) { this.missed = missed; return this; }
            public DailyStatBuilder rate(double rate) { this.rate = rate; return this; }

            public DailyStat build() {
                DailyStat s = new DailyStat();
                s.dayOfWeek = this.dayOfWeek;
                s.date = this.date;
                s.total = this.total;
                s.completed = this.completed;
                s.missed = this.missed;
                s.rate = this.rate;
                return s;
            }
        }

        public String getDayOfWeek() { return dayOfWeek; }
        public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; }

        public LocalDate getDate() { return date; }
        public void setDate(LocalDate date) { this.date = date; }

        public long getTotal() { return total; }
        public void setTotal(long total) { this.total = total; }

        public long getCompleted() { return completed; }
        public void setCompleted(long completed) { this.completed = completed; }

        public long getMissed() { return missed; }
        public void setMissed(long missed) { this.missed = missed; }

        public double getRate() { return rate; }
        public void setRate(double rate) { this.rate = rate; }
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

    public long getCompletedTasks() { return completedTasks; }
    public void setCompletedTasks(long completedTasks) { this.completedTasks = completedTasks; }

    public long getMissedTasks() { return missedTasks; }
    public void setMissedTasks(long missedTasks) { this.missedTasks = missedTasks; }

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
