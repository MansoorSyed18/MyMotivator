package com.lifegrid.dto;

public class ConsistencyAnalysisDto {

    private int currentStreak;
    private int longestStreak;
    private double periodConsistencyRate;
    private double previousPeriodConsistencyRate;
    private double changePercentage;
    private String trendDirection; // IMPROVED, DECLINED, STABLE, NO_PRIOR_DATA
    private String summaryMessage;

    public ConsistencyAnalysisDto() {}

    public ConsistencyAnalysisDto(int currentStreak, int longestStreak, double periodConsistencyRate,
                                  double previousPeriodConsistencyRate, double changePercentage,
                                  String trendDirection, String summaryMessage) {
        this.currentStreak = currentStreak;
        this.longestStreak = longestStreak;
        this.periodConsistencyRate = periodConsistencyRate;
        this.previousPeriodConsistencyRate = previousPeriodConsistencyRate;
        this.changePercentage = changePercentage;
        this.trendDirection = trendDirection;
        this.summaryMessage = summaryMessage;
    }

    public static ConsistencyAnalysisDtoBuilder builder() {
        return new ConsistencyAnalysisDtoBuilder();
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

    public double getPeriodConsistencyRate() {
        return periodConsistencyRate;
    }

    public void setPeriodConsistencyRate(double periodConsistencyRate) {
        this.periodConsistencyRate = periodConsistencyRate;
    }

    public double getPreviousPeriodConsistencyRate() {
        return previousPeriodConsistencyRate;
    }

    public void setPreviousPeriodConsistencyRate(double previousPeriodConsistencyRate) {
        this.previousPeriodConsistencyRate = previousPeriodConsistencyRate;
    }

    public double getChangePercentage() {
        return changePercentage;
    }

    public void setChangePercentage(double changePercentage) {
        this.changePercentage = changePercentage;
    }

    public String getTrendDirection() {
        return trendDirection;
    }

    public void setTrendDirection(String trendDirection) {
        this.trendDirection = trendDirection;
    }

    public String getSummaryMessage() {
        return summaryMessage;
    }

    public void setSummaryMessage(String summaryMessage) {
        this.summaryMessage = summaryMessage;
    }

    public static class ConsistencyAnalysisDtoBuilder {
        private int currentStreak;
        private int longestStreak;
        private double periodConsistencyRate;
        private double previousPeriodConsistencyRate;
        private double changePercentage;
        private String trendDirection;
        private String summaryMessage;

        public ConsistencyAnalysisDtoBuilder currentStreak(int currentStreak) {
            this.currentStreak = currentStreak;
            return this;
        }

        public ConsistencyAnalysisDtoBuilder longestStreak(int longestStreak) {
            this.longestStreak = longestStreak;
            return this;
        }

        public ConsistencyAnalysisDtoBuilder periodConsistencyRate(double periodConsistencyRate) {
            this.periodConsistencyRate = periodConsistencyRate;
            return this;
        }

        public ConsistencyAnalysisDtoBuilder previousPeriodConsistencyRate(double previousPeriodConsistencyRate) {
            this.previousPeriodConsistencyRate = previousPeriodConsistencyRate;
            return this;
        }

        public ConsistencyAnalysisDtoBuilder changePercentage(double changePercentage) {
            this.changePercentage = changePercentage;
            return this;
        }

        public ConsistencyAnalysisDtoBuilder trendDirection(String trendDirection) {
            this.trendDirection = trendDirection;
            return this;
        }

        public ConsistencyAnalysisDtoBuilder summaryMessage(String summaryMessage) {
            this.summaryMessage = summaryMessage;
            return this;
        }

        public ConsistencyAnalysisDto build() {
            return new ConsistencyAnalysisDto(currentStreak, longestStreak, periodConsistencyRate,
                    previousPeriodConsistencyRate, changePercentage, trendDirection, summaryMessage);
        }
    }
}
