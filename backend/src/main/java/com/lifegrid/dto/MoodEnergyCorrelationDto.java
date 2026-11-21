package com.lifegrid.dto;

public class MoodEnergyCorrelationDto {

    private Double avgMoodHighProductivityDays;
    private Double avgMoodLowProductivityDays;
    private Double avgEnergyHighProductivityDays;
    private Double avgEnergyLowProductivityDays;
    private int totalCorrelationDays;
    private String correlationInsight;
    private boolean hasSufficientMoodData;

    public MoodEnergyCorrelationDto() {}

    public MoodEnergyCorrelationDto(Double avgMoodHighProductivityDays, Double avgMoodLowProductivityDays,
                                    Double avgEnergyHighProductivityDays, Double avgEnergyLowProductivityDays,
                                    int totalCorrelationDays, String correlationInsight,
                                    boolean hasSufficientMoodData) {
        this.avgMoodHighProductivityDays = avgMoodHighProductivityDays;
        this.avgMoodLowProductivityDays = avgMoodLowProductivityDays;
        this.avgEnergyHighProductivityDays = avgEnergyHighProductivityDays;
        this.avgEnergyLowProductivityDays = avgEnergyLowProductivityDays;
        this.totalCorrelationDays = totalCorrelationDays;
        this.correlationInsight = correlationInsight;
        this.hasSufficientMoodData = hasSufficientMoodData;
    }

    public static MoodEnergyCorrelationDtoBuilder builder() {
        return new MoodEnergyCorrelationDtoBuilder();
    }

    public Double getAvgMoodHighProductivityDays() {
        return avgMoodHighProductivityDays;
    }

    public void setAvgMoodHighProductivityDays(Double avgMoodHighProductivityDays) {
        this.avgMoodHighProductivityDays = avgMoodHighProductivityDays;
    }

    public Double getAvgMoodLowProductivityDays() {
        return avgMoodLowProductivityDays;
    }

    public void setAvgMoodLowProductivityDays(Double avgMoodLowProductivityDays) {
        this.avgMoodLowProductivityDays = avgMoodLowProductivityDays;
    }

    public Double getAvgEnergyHighProductivityDays() {
        return avgEnergyHighProductivityDays;
    }

    public void setAvgEnergyHighProductivityDays(Double avgEnergyHighProductivityDays) {
        this.avgEnergyHighProductivityDays = avgEnergyHighProductivityDays;
    }

    public Double getAvgEnergyLowProductivityDays() {
        return avgEnergyLowProductivityDays;
    }

    public void setAvgEnergyLowProductivityDays(Double avgEnergyLowProductivityDays) {
        this.avgEnergyLowProductivityDays = avgEnergyLowProductivityDays;
    }

    public int getTotalCorrelationDays() {
        return totalCorrelationDays;
    }

    public void setTotalCorrelationDays(int totalCorrelationDays) {
        this.totalCorrelationDays = totalCorrelationDays;
    }

    public String getCorrelationInsight() {
        return correlationInsight;
    }

    public void setCorrelationInsight(String correlationInsight) {
        this.correlationInsight = correlationInsight;
    }

    public boolean isHasSufficientMoodData() {
        return hasSufficientMoodData;
    }

    public void setHasSufficientMoodData(boolean hasSufficientMoodData) {
        this.hasSufficientMoodData = hasSufficientMoodData;
    }

    public static class MoodEnergyCorrelationDtoBuilder {
        private Double avgMoodHighProductivityDays;
        private Double avgMoodLowProductivityDays;
        private Double avgEnergyHighProductivityDays;
        private Double avgEnergyLowProductivityDays;
        private int totalCorrelationDays;
        private String correlationInsight;
        private boolean hasSufficientMoodData;

        public MoodEnergyCorrelationDtoBuilder avgMoodHighProductivityDays(Double avgMoodHighProductivityDays) {
            this.avgMoodHighProductivityDays = avgMoodHighProductivityDays;
            return this;
        }

        public MoodEnergyCorrelationDtoBuilder avgMoodLowProductivityDays(Double avgMoodLowProductivityDays) {
            this.avgMoodLowProductivityDays = avgMoodLowProductivityDays;
            return this;
        }

        public MoodEnergyCorrelationDtoBuilder avgEnergyHighProductivityDays(Double avgEnergyHighProductivityDays) {
            this.avgEnergyHighProductivityDays = avgEnergyHighProductivityDays;
            return this;
        }

        public MoodEnergyCorrelationDtoBuilder avgEnergyLowProductivityDays(Double avgEnergyLowProductivityDays) {
            this.avgEnergyLowProductivityDays = avgEnergyLowProductivityDays;
            return this;
        }

        public MoodEnergyCorrelationDtoBuilder totalCorrelationDays(int totalCorrelationDays) {
            this.totalCorrelationDays = totalCorrelationDays;
            return this;
        }

        public MoodEnergyCorrelationDtoBuilder correlationInsight(String correlationInsight) {
            this.correlationInsight = correlationInsight;
            return this;
        }

        public MoodEnergyCorrelationDtoBuilder hasSufficientMoodData(boolean hasSufficientMoodData) {
            this.hasSufficientMoodData = hasSufficientMoodData;
            return this;
        }

        public MoodEnergyCorrelationDto build() {
            return new MoodEnergyCorrelationDto(avgMoodHighProductivityDays, avgMoodLowProductivityDays,
                    avgEnergyHighProductivityDays, avgEnergyLowProductivityDays, totalCorrelationDays,
                    correlationInsight, hasSufficientMoodData);
        }
    }
}
