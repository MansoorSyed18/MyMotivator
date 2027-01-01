package com.lifegrid.repository;

import com.lifegrid.model.Activity;
import com.lifegrid.model.TaskOccurrence;
import com.lifegrid.model.User;
import com.lifegrid.model.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TaskOccurrenceRepository extends JpaRepository<TaskOccurrence, Long> {

    List<TaskOccurrence> findByUserAndOccurrenceDateOrderByScheduledStartTimeAsc(User user, LocalDate date);

    List<TaskOccurrence> findByUserAndOccurrenceDateBetweenOrderByOccurrenceDateAscScheduledStartTimeAsc(
            User user, LocalDate startDate, LocalDate endDate);

    Optional<TaskOccurrence> findByIdAndUser(Long id, User user);

    List<TaskOccurrence> findByUserAndActivity(User user, Activity activity);

    boolean existsByUserAndActivityAndOccurrenceDate(User user, Activity activity, LocalDate date);

    // Finds all PENDING tasks for a given date or earlier (for scheduler audit log)
    @Query("SELECT t FROM TaskOccurrence t WHERE t.occurrenceDate <= :date AND t.status = :status")
    List<TaskOccurrence> findPendingTasksForDateOrEarlier(
            @Param("date") LocalDate date,
            @Param("status") TaskStatus status);

    // Finds all PENDING tasks for a given date where reminderAlertSent is false
    @Query("SELECT t FROM TaskOccurrence t WHERE t.occurrenceDate = :date AND t.status = :status AND t.reminderAlertSent = false")
    List<TaskOccurrence> findPendingTasksNeedingReminder(
            @Param("date") LocalDate date,
            @Param("status") TaskStatus status);

    // Overdue tasks: earlier date, or today with scheduledEndTime < currentTime
    @Query("SELECT t FROM TaskOccurrence t WHERE (t.occurrenceDate < :date OR (t.occurrenceDate = :date AND t.scheduledEndTime < :currentTime)) AND t.status = :status")
    List<TaskOccurrence> findOverdueTasks(
            @Param("date") LocalDate date,
            @Param("status") TaskStatus status,
            @Param("currentTime") LocalTime currentTime);

    // Missed tasks within a bounded lookback window whose missed email has not yet been handed off to SMTP
    @Query("SELECT t FROM TaskOccurrence t WHERE t.occurrenceDate BETWEEN :minDate AND :maxDate AND t.status = :status AND t.missedEmailSent = false")
    List<TaskOccurrence> findMissedTasksPendingEmail(
            @Param("minDate") LocalDate minDate,
            @Param("maxDate") LocalDate maxDate,
            @Param("status") TaskStatus status);

    long countByUserAndOccurrenceDate(User user, LocalDate date);
    long countByUserAndOccurrenceDateAndStatus(User user, LocalDate date, TaskStatus status);

    List<TaskOccurrence> findByUserOrderByOccurrenceDateAsc(User user);

    List<TaskOccurrence> findByUserAndOccurrenceDateLessThanEqualOrderByOccurrenceDateAsc(User user, LocalDate maxDate);
}
