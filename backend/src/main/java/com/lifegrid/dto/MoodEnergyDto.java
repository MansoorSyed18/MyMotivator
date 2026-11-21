package com.lifegrid.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class MoodEnergyDto {

    private Long id;
    private LocalDate date;
    private int moodScore;
    private int energyScore;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public MoodEnergyDto() {}

    public MoodEnergyDto(Long id, LocalDate date, int moodScore, int energyScore, String notes,
                         LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.date = date;
        this.moodScore = moodScore;
        this.energyScore = energyScore;
        this.notes = notes;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static MoodEnergyDtoBuilder builder() {
        return new MoodEnergyDtoBuilder();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public static class MoodEnergyDtoBuilder {
        private Long id;
        private LocalDate date;
        private int moodScore;
        private int energyScore;
        private String notes;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public MoodEnergyDtoBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public MoodEnergyDtoBuilder date(LocalDate date) {
            this.date = date;
            return this;
        }

        public MoodEnergyDtoBuilder moodScore(int moodScore) {
            this.moodScore = moodScore;
            return this;
        }

        public MoodEnergyDtoBuilder energyScore(int energyScore) {
            this.energyScore = energyScore;
            return this;
        }

        public MoodEnergyDtoBuilder notes(String notes) {
            this.notes = notes;
            return this;
        }

        public MoodEnergyDtoBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public MoodEnergyDtoBuilder updatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public MoodEnergyDto build() {
            return new MoodEnergyDto(id, date, moodScore, energyScore, notes, createdAt, updatedAt);
        }
    }
}
