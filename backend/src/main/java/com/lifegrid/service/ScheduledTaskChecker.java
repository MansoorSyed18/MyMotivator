package com.lifegrid.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class ScheduledTaskChecker {

    private static final Logger log = LoggerFactory.getLogger(ScheduledTaskChecker.class);

    private final TaskTrackingService taskTrackingService;
    private final AtomicBoolean cycleRunning = new AtomicBoolean(false);

    public ScheduledTaskChecker(TaskTrackingService taskTrackingService) {
        this.taskTrackingService = taskTrackingService;
    }

    /**
     * Runs immediately after backend startup completes so any activities missed
     * while the server was temporarily stopped are recovered right away.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void runStartupRecovery() {
        log.info("[STARTUP_RECOVERY] Backend ready — running immediate missed-task & notification recovery scan.");
        scanAndHandleOverdueTasks();
    }

    // Runs 60 seconds after the previous cycle finishes (prevents overlapping cycles)
    @Scheduled(fixedDelay = 60000, initialDelay = 60000)
    public void scanAndHandleOverdueTasks() {
        if (!cycleRunning.compareAndSet(false, true)) {
            log.warn("[SCHEDULED_HEARTBEAT] Previous scheduler cycle is still running; skipping overlapping trigger.");
            return;
        }
        ZonedDateTime startTime = ZonedDateTime.now(TaskTrackingService.KOLKATA_ZONE);
        log.info("[SCHEDULED_HEARTBEAT] ScheduledTaskChecker triggered at {} (Asia/Kolkata)", startTime);
        try {
            taskTrackingService.checkAndMarkMissedTasksGlobally();
            log.info("[SCHEDULED_HEARTBEAT] ScheduledTaskChecker finished cycle in {} ms",
                    Duration.between(startTime, ZonedDateTime.now(TaskTrackingService.KOLKATA_ZONE)).toMillis());
        } catch (Exception e) {
            log.error("[SCHEDULED_HEARTBEAT] Error during scheduled overdue task checking: {}", e.getMessage(), e);
        } finally {
            cycleRunning.set(false);
        }
    }
}
