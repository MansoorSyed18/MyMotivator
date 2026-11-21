package com.lifegrid.dto;

import java.util.List;

public class MonthlyMoodEnergyDto {

    private int year;
    private int month;
    private double averageMood;
    private double averageEnergy;
    private int totalCheckIns;
    private int daysInMonth;
    private List<MoodEnergyDto> dailyLogs;

    public MonthlyMoodEnergyDto() {}

    public MonthlyMoodEnergyDto(int year, int month, double averageMood, double averageEnergy,
                                int totalCheckIns, int daysInMonth, List<MoodEnergyDto> dailyLogs) {
        this.year = year;
        this.month = month;
        this.averageMood = averageMood;
        this.averageEnergy = averageEnergy;
        this.totalCheckIns = totalCheckIns;
        this.daysInMonth = daysInMonth;
        this.dailyLogs = dailyLogs;
    }

    public static MonthlyMoodEnergyDtoBuilder builder() {
        return new MonthlyMoodEnergyDtoBuilder();
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public double getAverageMood() {
        return averageMood;
    }

    public void setAverageMood(double averageMood) {
        this.averageMood = averageMood;
    }

    public double getAverageEnergy() {
        return averageEnergy;
    }

    public void setAverageEnergy(double averageEnergy) {
        this.averageEnergy = averageEnergy;
    }

    public int getTotalCheckIns() {
        return totalCheckIns;
    }

    public void setTotalCheckIns(int totalCheckIns) {
        this.totalCheckIns = totalCheckIns;
    }

    public int getDaysInMonth() {
        return daysInMonth;
    }

    public void setDaysInMonth(int daysInMonth) {
        this.daysInMonth = daysInMonth;
    }

    public List<MoodEnergyDto> getDailyLogs() {
        return dailyLogs;
    }

    public void setDailyLogs(List<MoodEnergyDto> dailyLogs) {
        this.dailyLogs = dailyLogs;
    }

    public static class MonthlyMoodEnergyDtoBuilder {
        private int year;
        private int month;
        private double averageMood;
        private double averageEnergy;
        private int totalCheckIns;
        private int daysInMonth;
        private List<MoodEnergyDto> dailyLogs;

        public MonthlyMoodEnergyDtoBuilder year(int year) {
            this.year = year;
            return this;
        }

        public MonthlyMoodEnergyDtoBuilder month(int month) {
            this.month = month;
            return this;
        }

        public MonthlyMoodEnergyDtoBuilder averageMood(double averageMood) {
            this.averageMood = averageMood;
            return this;
        }

        public MonthlyMoodEnergyDtoBuilder averageEnergy(double averageEnergy) {
            this.averageEnergy = averageEnergy;
            return this;
        }

        public MonthlyMoodEnergyDtoBuilder totalCheckIns(int totalCheckIns) {
            this.totalCheckIns = totalCheckIns;
            return this;
        }

        public MonthlyMoodEnergyDtoBuilder daysInMonth(int daysInMonth) {
            this.daysInMonth = daysInMonth;
            return this;
        }

        public MonthlyMoodEnergyDtoBuilder dailyLogs(List<MoodEnergyDto> dailyLogs) {
            this.dailyLogs = dailyLogs;
            return this;
        }

        public MonthlyMoodEnergyDto build() {
            return new MonthlyMoodEnergyDto(year, month, averageMood, averageEnergy, totalCheckIns, daysInMonth, dailyLogs);
        }
    }
}
