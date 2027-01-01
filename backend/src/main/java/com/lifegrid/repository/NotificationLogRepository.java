package com.lifegrid.repository;

import com.lifegrid.model.NotificationLog;
import com.lifegrid.model.TaskOccurrence;
import com.lifegrid.model.User;
import com.lifegrid.model.enums.NotificationChannel;
import com.lifegrid.model.enums.NotificationEventType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationLogRepository extends JpaRepository<NotificationLog, Long> {
    List<NotificationLog> findByUserOrderBySentAtDesc(User user);
    List<NotificationLog> findTop20ByUserOrderBySentAtDesc(User user);
    List<NotificationLog> findTop50ByUserOrderBySentAtDesc(User user);
    Optional<NotificationLog> findByProviderMessageSid(String providerMessageSid);
    long countByTaskOccurrenceAndEventTypeAndChannelAndStatus(
            TaskOccurrence taskOccurrence,
            NotificationEventType eventType,
            NotificationChannel channel,
            String status);
    Optional<NotificationLog> findTopByTaskOccurrenceAndEventTypeAndChannelOrderBySentAtDesc(
            TaskOccurrence taskOccurrence,
            NotificationEventType eventType,
            NotificationChannel channel);
}
