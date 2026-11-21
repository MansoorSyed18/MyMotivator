package com.lifegrid.dto;

import java.time.LocalDate;

public class DailyDensityDto {

    private LocalDate date;
    private long completedCount;
    private long totalCount;
    private int densityLevel; // 0 to 4
    private boolean qualified;
    private boolean isToday;
    private boolean isFuture;

    public DailyDensityDto() {}

    public DailyDensityDto(LocalDate date, long completedCount, long totalCount, int densityLevel,
                           boolean qualified, boolean isToday, boolean isFuture) {
        this.date = date;
        this.completedCount = completedCount;
        this.totalCount = totalCount;
        this.densityLevel = densityLevel;
        this.qualified = qualified;
        this.isToday = isToday;
        this.isFuture = isFuture;
    }

    public static DailyDensityDtoBuilder builder() {
        return new DailyDensityDtoBuilder();
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public long getCompletedCount() {
        return completedCount;
    }

    public void setCompletedCount(long completedCount) {
        this.completedCount = completedCount;
    }

    public long getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(long totalCount) {
        this.totalCount = totalCount;
    }

    public int getDensityLevel() {
        return densityLevel;
    }

    public void setDensityLevel(int densityLevel) {
        this.densityLevel = densityLevel;
    }

    public boolean isQualified() {
        return qualified;
    }

    public void setQualified(boolean qualified) {
        this.qualified = qualified;
    }

    public boolean isToday() {
        return isToday;
    }

    public void setToday(boolean today) {
        isToday = today;
    }

    public boolean isFuture() {
        return isFuture;
    }

    public void setFuture(boolean future) {
        isFuture = future;
    }

    public static class DailyDensityDtoBuilder {
        private LocalDate date;
        private long completedCount;
        private long totalCount;
        private int densityLevel;
        private boolean qualified;
        private boolean isToday;
        private boolean isFuture;

        public DailyDensityDtoBuilder date(LocalDate date) {
            this.date = date;
            return this;
        }

        public DailyDensityDtoBuilder completedCount(long completedCount) {
            this.completedCount = completedCount;
            return this;
        }

        public DailyDensityDtoBuilder totalCount(long totalCount) {
            this.totalCount = totalCount;
            return this;
        }

        public DailyDensityDtoBuilder densityLevel(int densityLevel) {
            this.densityLevel = densityLevel;
            return this;
        }

        public DailyDensityDtoBuilder qualified(boolean qualified) {
            this.qualified = qualified;
            return this;
        }

        public DailyDensityDtoBuilder isToday(boolean isToday) {
            this.isToday = isToday;
            return this;
        }

        public DailyDensityDtoBuilder isFuture(boolean isFuture) {
            this.isFuture = isFuture;
            return this;
        }

        public DailyDensityDto build() {
            return new DailyDensityDto(date, completedCount, totalCount, densityLevel, qualified, isToday, isFuture);
        }
    }
}
