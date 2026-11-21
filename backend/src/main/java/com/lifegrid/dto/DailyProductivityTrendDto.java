package com.lifegrid.dto;

import java.time.LocalDate;

public class DailyProductivityTrendDto {

    private LocalDate date;
    private String dayOfWeek;
    private long totalScheduled;
    private long completed;
    private long missed;
    private double completionRate;
    private Integer moodScore;
    private Integer energyScore;

    public DailyProductivityTrendDto() {}

    public DailyProductivityTrendDto(LocalDate date, String dayOfWeek, long totalScheduled,
                                     long completed, long missed, double completionRate,
                                     Integer moodScore, Integer energyScore) {
        this.date = date;
        this.dayOfWeek = dayOfWeek;
        this.totalScheduled = totalScheduled;
        this.completed = completed;
        this.missed = missed;
        this.completionRate = completionRate;
        this.moodScore = moodScore;
        this.energyScore = energyScore;
    }

    public static DailyProductivityTrendDtoBuilder builder() {
        return new DailyProductivityTrendDtoBuilder();
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public long getTotalScheduled() {
        return totalScheduled;
    }

    public void setTotalScheduled(long totalScheduled) {
        this.totalScheduled = totalScheduled;
    }

    public long getCompleted() {
        return completed;
    }

    public void setCompleted(long completed) {
        this.completed = completed;
    }

    public long getMissed() {
        return missed;
    }

    public void setMissed(long missed) {
        this.missed = missed;
    }

    public double getCompletionRate() {
        return completionRate;
    }

    public void setCompletionRate(double completionRate) {
        this.completionRate = completionRate;
    }

    public Integer getMoodScore() {
        return moodScore;
    }

    public void setMoodScore(Integer moodScore) {
        this.moodScore = moodScore;
    }

    public Integer getEnergyScore() {
        return energyScore;
    }

    public void setEnergyScore(Integer energyScore) {
        this.energyScore = energyScore;
    }

    public static class DailyProductivityTrendDtoBuilder {
        private LocalDate date;
        private String dayOfWeek;
        private long totalScheduled;
        private long completed;
        private long missed;
        private double completionRate;
        private Integer moodScore;
        private Integer energyScore;

        public DailyProductivityTrendDtoBuilder date(LocalDate date) {
            this.date = date;
            return this;
        }

        public DailyProductivityTrendDtoBuilder dayOfWeek(String dayOfWeek) {
            this.dayOfWeek = dayOfWeek;
            return this;
        }

        public DailyProductivityTrendDtoBuilder totalScheduled(long totalScheduled) {
            this.totalScheduled = totalScheduled;
            return this;
        }

        public DailyProductivityTrendDtoBuilder completed(long completed) {
            this.completed = completed;
            return this;
        }

        public DailyProductivityTrendDtoBuilder missed(long missed) {
            this.missed = missed;
            return this;
        }

        public DailyProductivityTrendDtoBuilder completionRate(double completionRate) {
            this.completionRate = completionRate;
            return this;
        }

        public DailyProductivityTrendDtoBuilder moodScore(Integer moodScore) {
            this.moodScore = moodScore;
            return this;
        }

        public DailyProductivityTrendDtoBuilder energyScore(Integer energyScore) {
            this.energyScore = energyScore;
            return this;
        }

        public DailyProductivityTrendDto build() {
            return new DailyProductivityTrendDto(date, dayOfWeek, totalScheduled, completed, missed, completionRate, moodScore, energyScore);
        }
    }
}
