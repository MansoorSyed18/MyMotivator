package com.lifegrid.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class MoodEnergyRequest {

    private LocalDate date;

    @Min(value = 1, message = "Mood score must be at least 1")
    @Max(value = 10, message = "Mood score cannot exceed 10")
    private int moodScore;

    @Min(value = 1, message = "Energy score must be at least 1")
    @Max(value = 10, message = "Energy score cannot exceed 10")
    private int energyScore;

    @Size(max = 1000, message = "Notes cannot exceed 1000 characters")
    private String notes;

    public MoodEnergyRequest() {}

    public MoodEnergyRequest(LocalDate date, int moodScore, int energyScore, String notes) {
        this.date = date;
        this.moodScore = moodScore;
        this.energyScore = energyScore;
        this.notes = notes;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public int getMoodScore() {
        return moodScore;
    }

    public void setMoodScore(int moodScore) {
        this.moodScore = moodScore;
    }

    public int getEnergyScore() {
        return energyScore;
    }

    public void setEnergyScore(int energyScore) {
        this.energyScore = energyScore;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
