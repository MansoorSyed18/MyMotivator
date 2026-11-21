package com.lifegrid.repository;

import com.lifegrid.model.MoodEnergyLog;
import com.lifegrid.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MoodEnergyLogRepository extends JpaRepository<MoodEnergyLog, Long> {

    Optional<MoodEnergyLog> findByUserAndLogDate(User user, LocalDate logDate);

    List<MoodEnergyLog> findByUserAndLogDateBetweenOrderByLogDateAsc(User user, LocalDate startDate, LocalDate endDate);

    boolean existsByUserAndLogDate(User user, LocalDate logDate);

    long countByUserAndLogDateBetween(User user, LocalDate startDate, LocalDate endDate);
}
