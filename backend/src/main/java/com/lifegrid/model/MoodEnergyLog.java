package com.lifegrid.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "mood_energy_logs",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_user_log_date", columnNames = {"user_id", "log_date"})
        },
        indexes = {
                @Index(name = "idx_user_log_date", columnList = "user_id, log_date")
        })
public class MoodEnergyLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @Column(name = "log_date", nullable = false)
    private LocalDate logDate;

    @Column(name = "mood_score", nullable = false)
    private int moodScore; // 1 to 10

    @Column(name = "energy_score", nullable = false)
    private int energyScore; // 1 to 10

    @Column(name = "notes", length = 1000)
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public MoodEnergyLog() {}

    public MoodEnergyLog(Long id, User user, LocalDate logDate, int moodScore, int energyScore,
                         String notes, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.user = user;
        this.logDate = logDate;
        this.moodScore = moodScore;
        this.energyScore = energyScore;
        this.notes = notes;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static MoodEnergyLogBuilder builder() {
        return new MoodEnergyLogBuilder();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDate getLogDate() {
        return logDate;
    }

    public void setLogDate(LocalDate logDate) {
        this.logDate = logDate;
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

    public static class MoodEnergyLogBuilder {
        private Long id;
        private User user;
        private LocalDate logDate;
        private int moodScore;
        private int energyScore;
        private String notes;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public MoodEnergyLogBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public MoodEnergyLogBuilder user(User user) {
            this.user = user;
            return this;
        }

        public MoodEnergyLogBuilder logDate(LocalDate logDate) {
            this.logDate = logDate;
            return this;
        }

        public MoodEnergyLogBuilder moodScore(int moodScore) {
            this.moodScore = moodScore;
            return this;
        }

        public MoodEnergyLogBuilder energyScore(int energyScore) {
            this.energyScore = energyScore;
            return this;
        }

        public MoodEnergyLogBuilder notes(String notes) {
            this.notes = notes;
            return this;
        }

        public MoodEnergyLogBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public MoodEnergyLogBuilder updatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public MoodEnergyLog build() {
            return new MoodEnergyLog(id, user, logDate, moodScore, energyScore, notes, createdAt, updatedAt);
        }
    }
}
