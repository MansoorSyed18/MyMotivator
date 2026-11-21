package com.lifegrid.dto;

import java.time.LocalDate;
import java.util.List;

public class ProductivityIntelligenceDto {

    private String period; // WEEKLY or MONTHLY
    private LocalDate startDate;
    private LocalDate endDate;

    // Overall metrics
    private long totalScheduled;
    private long totalCompleted;
    private long totalMissed;
    private long totalPending;
    private double overallCompletionRate;

    // Time-based
    private List<TimeWindowProductivityDto> timeWindows;
    private String bestTimePeriod;
    private String lowestTimePeriod;

    // Mood & Energy
    private MoodEnergyCorrelationDto moodEnergyCorrelation;

    // Consistency
    private ConsistencyAnalysisDto consistency;

    // Daily Trend for charts
    private List<DailyProductivityTrendDto> dailyTrends;

    // Generated Insights
    private List<InsightDto> insights;

    // Data coverage flags
    private boolean hasEnoughData;
    private String dataCoverageSummary;

    public ProductivityIntelligenceDto() {}

    public ProductivityIntelligenceDto(String period, LocalDate startDate, LocalDate endDate,
                                       long totalScheduled, long totalCompleted, long totalMissed,
                                       long totalPending, double overallCompletionRate,
                                       List<TimeWindowProductivityDto> timeWindows,
                                       String bestTimePeriod, String lowestTimePeriod,
                                       MoodEnergyCorrelationDto moodEnergyCorrelation,
                                       ConsistencyAnalysisDto consistency,
                                       List<DailyProductivityTrendDto> dailyTrends,
                                       List<InsightDto> insights, boolean hasEnoughData,
                                       String dataCoverageSummary) {
        this.period = period;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalScheduled = totalScheduled;
        this.totalCompleted = totalCompleted;
        this.totalMissed = totalMissed;
        this.totalPending = totalPending;
        this.overallCompletionRate = overallCompletionRate;
        this.timeWindows = timeWindows;
        this.bestTimePeriod = bestTimePeriod;
        this.lowestTimePeriod = lowestTimePeriod;
        this.moodEnergyCorrelation = moodEnergyCorrelation;
        this.consistency = consistency;
        this.dailyTrends = dailyTrends;
        this.insights = insights;
        this.hasEnoughData = hasEnoughData;
        this.dataCoverageSummary = dataCoverageSummary;
    }

    public static ProductivityIntelligenceDtoBuilder builder() {
        return new ProductivityIntelligenceDtoBuilder();
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public long getTotalScheduled() {
        return totalScheduled;
    }

    public void setTotalScheduled(long totalScheduled) {
        this.totalScheduled = totalScheduled;
    }

    public long getTotalCompleted() {
        return totalCompleted;
    }

    public void setTotalCompleted(long totalCompleted) {
        this.totalCompleted = totalCompleted;
    }

    public long getTotalMissed() {
        return totalMissed;
    }

    public void setTotalMissed(long totalMissed) {
        this.totalMissed = totalMissed;
    }

    public long getTotalPending() {
        return totalPending;
    }

    public void setTotalPending(long totalPending) {
        this.totalPending = totalPending;
    }

    public double getOverallCompletionRate() {
        return overallCompletionRate;
    }

    public void setOverallCompletionRate(double overallCompletionRate) {
        this.overallCompletionRate = overallCompletionRate;
    }

    public List<TimeWindowProductivityDto> getTimeWindows() {
        return timeWindows;
    }

    public void setTimeWindows(List<TimeWindowProductivityDto> timeWindows) {
        this.timeWindows = timeWindows;
    }

    public String getBestTimePeriod() {
        return bestTimePeriod;
    }

    public void setBestTimePeriod(String bestTimePeriod) {
        this.bestTimePeriod = bestTimePeriod;
    }

    public String getLowestTimePeriod() {
        return lowestTimePeriod;
    }

    public void setLowestTimePeriod(String lowestTimePeriod) {
        this.lowestTimePeriod = lowestTimePeriod;
    }

    public MoodEnergyCorrelationDto getMoodEnergyCorrelation() {
        return moodEnergyCorrelation;
    }

    public void setMoodEnergyCorrelation(MoodEnergyCorrelationDto moodEnergyCorrelation) {
        this.moodEnergyCorrelation = moodEnergyCorrelation;
    }

    public ConsistencyAnalysisDto getConsistency() {
        return consistency;
    }

    public void setConsistency(ConsistencyAnalysisDto consistency) {
        this.consistency = consistency;
    }

    public List<DailyProductivityTrendDto> getDailyTrends() {
        return dailyTrends;
    }

    public void setDailyTrends(List<DailyProductivityTrendDto> dailyTrends) {
        this.dailyTrends = dailyTrends;
    }

    public List<InsightDto> getInsights() {
        return insights;
    }

    public void setInsights(List<InsightDto> insights) {
        this.insights = insights;
    }

    public boolean isHasEnoughData() {
        return hasEnoughData;
    }

    public void setHasEnoughData(boolean hasEnoughData) {
        this.hasEnoughData = hasEnoughData;
    }

    public String getDataCoverageSummary() {
        return dataCoverageSummary;
    }

    public void setDataCoverageSummary(String dataCoverageSummary) {
        this.dataCoverageSummary = dataCoverageSummary;
    }

    public static class ProductivityIntelligenceDtoBuilder {
        private String period;
        private LocalDate startDate;
        private LocalDate endDate;
        private long totalScheduled;
        private long totalCompleted;
        private long totalMissed;
        private long totalPending;
        private double overallCompletionRate;
        private List<TimeWindowProductivityDto> timeWindows;
        private String bestTimePeriod;
        private String lowestTimePeriod;
        private MoodEnergyCorrelationDto moodEnergyCorrelation;
        private ConsistencyAnalysisDto consistency;
        private List<DailyProductivityTrendDto> dailyTrends;
        private List<InsightDto> insights;
        private boolean hasEnoughData;
        private String dataCoverageSummary;

        public ProductivityIntelligenceDtoBuilder period(String period) {
            this.period = period;
            return this;
        }

        public ProductivityIntelligenceDtoBuilder startDate(LocalDate startDate) {
            this.startDate = startDate;
            return this;
        }

        public ProductivityIntelligenceDtoBuilder endDate(LocalDate endDate) {
            this.endDate = endDate;
            return this;
        }

        public ProductivityIntelligenceDtoBuilder totalScheduled(long totalScheduled) {
            this.totalScheduled = totalScheduled;
            return this;
        }

        public ProductivityIntelligenceDtoBuilder totalCompleted(long totalCompleted) {
            this.totalCompleted = totalCompleted;
            return this;
        }

        public ProductivityIntelligenceDtoBuilder totalMissed(long totalMissed) {
            this.totalMissed = totalMissed;
            return this;
        }

        public ProductivityIntelligenceDtoBuilder totalPending(long totalPending) {
            this.totalPending = totalPending;
            return this;
        }

        public ProductivityIntelligenceDtoBuilder overallCompletionRate(double overallCompletionRate) {
            this.overallCompletionRate = overallCompletionRate;
            return this;
        }

        public ProductivityIntelligenceDtoBuilder timeWindows(List<TimeWindowProductivityDto> timeWindows) {
            this.timeWindows = timeWindows;
            return this;
        }

        public ProductivityIntelligenceDtoBuilder bestTimePeriod(String bestTimePeriod) {
            this.bestTimePeriod = bestTimePeriod;
            return this;
        }

        public ProductivityIntelligenceDtoBuilder lowestTimePeriod(String lowestTimePeriod) {
            this.lowestTimePeriod = lowestTimePeriod;
            return this;
        }

        public ProductivityIntelligenceDtoBuilder moodEnergyCorrelation(MoodEnergyCorrelationDto moodEnergyCorrelation) {
            this.moodEnergyCorrelation = moodEnergyCorrelation;
            return this;
        }

        public ProductivityIntelligenceDtoBuilder consistency(ConsistencyAnalysisDto consistency) {
            this.consistency = consistency;
            return this;
        }

        public ProductivityIntelligenceDtoBuilder dailyTrends(List<DailyProductivityTrendDto> dailyTrends) {
            this.dailyTrends = dailyTrends;
            return this;
        }

        public ProductivityIntelligenceDtoBuilder insights(List<InsightDto> insights) {
            this.insights = insights;
            return this;
        }

        public ProductivityIntelligenceDtoBuilder hasEnoughData(boolean hasEnoughData) {
            this.hasEnoughData = hasEnoughData;
            return this;
        }

        public ProductivityIntelligenceDtoBuilder dataCoverageSummary(String dataCoverageSummary) {
            this.dataCoverageSummary = dataCoverageSummary;
            return this;
        }

        public ProductivityIntelligenceDto build() {
            return new ProductivityIntelligenceDto(period, startDate, endDate, totalScheduled, totalCompleted, totalMissed, totalPending, overallCompletionRate, timeWindows, bestTimePeriod, lowestTimePeriod, moodEnergyCorrelation, consistency, dailyTrends, insights, hasEnoughData, dataCoverageSummary);
        }
    }
}
