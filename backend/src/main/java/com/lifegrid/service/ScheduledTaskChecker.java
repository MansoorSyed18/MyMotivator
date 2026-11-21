package com.lifegrid.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.ZonedDateTime;

@Component
public class ScheduledTaskChecker {

    private static final Logger log = LoggerFactory.getLogger(ScheduledTaskChecker.class);

    private final TaskTrackingService taskTrackingService;

    public ScheduledTaskChecker(TaskTrackingService taskTrackingService) {
        this.taskTrackingService = taskTrackingService;
    }

    // Runs every 60 seconds (60000ms) with an initial delay of 10s
    @Scheduled(fixedRate = 60000, initialDelay = 10000)
    public void scanAndHandleOverdueTasks() {
        ZonedDateTime startTime = ZonedDateTime.now(TaskTrackingService.KOLKATA_ZONE);
        log.info("[SCHEDULED_HEARTBEAT] ScheduledTaskChecker triggered at {} (Asia/Kolkata)", startTime);
        try {
            taskTrackingService.checkAndMarkMissedTasksGlobally();
            log.info("[SCHEDULED_HEARTBEAT] ScheduledTaskChecker finished cycle in {} ms",
                    Duration.between(startTime, ZonedDateTime.now(TaskTrackingService.KOLKATA_ZONE)).toMillis());
        } catch (Exception e) {
            log.error("[SCHEDULED_HEARTBEAT] Error during scheduled overdue task checking: {}", e.getMessage(), e);
        }
    }
}
