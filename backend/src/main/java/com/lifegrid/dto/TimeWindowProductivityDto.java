package com.lifegrid.dto;

public class TimeWindowProductivityDto {

    private String windowName; // Morning, Afternoon, Evening
    private String timeRange;  // 5:00 AM - 12:00 PM
    private long totalScheduled;
    private long totalCompleted;
    private long totalMissed;
    private double completionRate;
    private boolean isBest;
    private boolean isLowest;

    public TimeWindowProductivityDto() {}

    public TimeWindowProductivityDto(String windowName, String timeRange, long totalScheduled,
                                     long totalCompleted, long totalMissed, double completionRate,
                                     boolean isBest, boolean isLowest) {
        this.windowName = windowName;
        this.timeRange = timeRange;
        this.totalScheduled = totalScheduled;
        this.totalCompleted = totalCompleted;
        this.totalMissed = totalMissed;
        this.completionRate = completionRate;
        this.isBest = isBest;
        this.isLowest = isLowest;
    }

    public static TimeWindowProductivityDtoBuilder builder() {
        return new TimeWindowProductivityDtoBuilder();
    }

    public String getWindowName() {
        return windowName;
    }

    public void setWindowName(String windowName) {
        this.windowName = windowName;
    }

    public String getTimeRange() {
        return timeRange;
    }

    public void setTimeRange(String timeRange) {
        this.timeRange = timeRange;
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

    public double getCompletionRate() {
        return completionRate;
    }

    public void setCompletionRate(double completionRate) {
        this.completionRate = completionRate;
    }

    public boolean isBest() {
        return isBest;
    }

    public void setBest(boolean best) {
        isBest = best;
    }

    public boolean isLowest() {
        return isLowest;
    }

    public void setLowest(boolean lowest) {
        isLowest = lowest;
    }

    public static class TimeWindowProductivityDtoBuilder {
        private String windowName;
        private String timeRange;
        private long totalScheduled;
        private long totalCompleted;
        private long totalMissed;
        private double completionRate;
        private boolean isBest;
        private boolean isLowest;

        public TimeWindowProductivityDtoBuilder windowName(String windowName) {
            this.windowName = windowName;
            return this;
        }

        public TimeWindowProductivityDtoBuilder timeRange(String timeRange) {
            this.timeRange = timeRange;
            return this;
        }

        public TimeWindowProductivityDtoBuilder totalScheduled(long totalScheduled) {
            this.totalScheduled = totalScheduled;
            return this;
        }

        public TimeWindowProductivityDtoBuilder totalCompleted(long totalCompleted) {
            this.totalCompleted = totalCompleted;
            return this;
        }

        public TimeWindowProductivityDtoBuilder totalMissed(long totalMissed) {
            this.totalMissed = totalMissed;
            return this;
        }

        public TimeWindowProductivityDtoBuilder completionRate(double completionRate) {
            this.completionRate = completionRate;
            return this;
        }

        public TimeWindowProductivityDtoBuilder isBest(boolean isBest) {
            this.isBest = isBest;
            return this;
        }

        public TimeWindowProductivityDtoBuilder isLowest(boolean isLowest) {
            this.isLowest = isLowest;
            return this;
        }

        public TimeWindowProductivityDto build() {
            return new TimeWindowProductivityDto(windowName, timeRange, totalScheduled, totalCompleted, totalMissed, completionRate, isBest, isLowest);
        }
    }
}
