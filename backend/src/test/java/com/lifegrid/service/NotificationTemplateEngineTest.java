package com.lifegrid.service;

import com.lifegrid.model.Activity;
import com.lifegrid.model.TaskOccurrence;
import com.lifegrid.model.enums.NotificationChannel;
import com.lifegrid.model.enums.NotificationEventType;
import com.lifegrid.model.enums.Priority;
import com.lifegrid.model.enums.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

public class NotificationTemplateEngineTest {

    private NotificationTemplateEngine engine;

    @BeforeEach
    void setUp() {
        engine = new NotificationTemplateEngine();
    }

    @Test
    void testMissedReadingTaskGeneratesReadingSpecificMessage() {
        Activity readingActivity = Activity.builder()
                .title("Reading a book")
                .category("Study")
                .priority(Priority.HIGH)
                .startTime(LocalTime.of(20, 0))
                .endTime(LocalTime.of(20, 30))
                .build();

        TaskOccurrence task = TaskOccurrence.builder()
                .activity(readingActivity)
                .occurrenceDate(LocalDate.of(2026, 11, 11))
                .scheduledStartTime(LocalTime.of(20, 0))
                .scheduledEndTime(LocalTime.of(20, 30))
                .status(TaskStatus.MISSED)
                .build();

        String message = engine.resolveMessage(null, task, NotificationEventType.TASK_MISSED, NotificationChannel.EMAIL);

        assertTrue(message.contains("Reading a book"), "Message must dynamically contain activity title");
        assertTrue(message.contains("8:00 PM") || message.contains("20:00"), "Message must contain scheduled start time");
        assertTrue(message.contains("8:30 PM") || message.contains("20:30"), "Message must contain scheduled end time");
        assertTrue(message.contains("11 November 2026"), "Message must contain formatted date");
        assertFalse(message.contains("{taskName}"), "Message should not contain unresolved placeholder");
    }

    @Test
    void testMissedExerciseTaskGeneratesExerciseSpecificMessage() {
        Activity exerciseActivity = Activity.builder()
                .title("Evening Cardio & Fitness")
                .category("Health")
                .priority(Priority.MEDIUM)
                .startTime(LocalTime.of(18, 0))
                .endTime(LocalTime.of(19, 0))
                .build();

        TaskOccurrence task = TaskOccurrence.builder()
                .activity(exerciseActivity)
                .occurrenceDate(LocalDate.of(2026, 11, 11))
                .scheduledStartTime(LocalTime.of(18, 0))
                .scheduledEndTime(LocalTime.of(19, 0))
                .status(TaskStatus.MISSED)
                .build();

        String message = engine.resolveMessage(null, task, NotificationEventType.TASK_MISSED, NotificationChannel.EMAIL);

        assertTrue(message.contains("Evening Cardio & Fitness"));
        assertTrue(message.contains("6:00 PM"));
        assertTrue(message.contains("7:00 PM"));
    }

    @Test
    void testMissedAssignmentTaskGeneratesAssignmentSpecificMessage() {
        Activity assignmentActivity = Activity.builder()
                .title("Complete Physics Assignment")
                .category("Study")
                .priority(Priority.HIGH)
                .startTime(LocalTime.of(14, 0))
                .endTime(LocalTime.of(16, 0))
                .build();

        TaskOccurrence task = TaskOccurrence.builder()
                .activity(assignmentActivity)
                .occurrenceDate(LocalDate.of(2026, 11, 11))
                .scheduledStartTime(LocalTime.of(14, 0))
                .scheduledEndTime(LocalTime.of(16, 0))
                .status(TaskStatus.MISSED)
                .build();

        String message = engine.resolveMessage(null, task, NotificationEventType.TASK_MISSED, NotificationChannel.WHATSAPP);

        assertTrue(message.contains("Complete Physics Assignment"));
        assertTrue(message.contains("Study"));
        assertTrue(message.contains("2:00 PM"));
        assertTrue(message.contains("4:00 PM"));
    }

    @Test
    void testCustomMessageReplacesAllSupportedPlaceholders() {
        Activity activity = Activity.builder()
                .title("Deep Coding")
                .category("Work")
                .description("Build notification template engine")
                .startTime(LocalTime.of(9, 0))
                .endTime(LocalTime.of(11, 0))
                .build();

        TaskOccurrence task = TaskOccurrence.builder()
                .activity(activity)
                .occurrenceDate(LocalDate.of(2026, 11, 11))
                .scheduledStartTime(LocalTime.of(9, 0))
                .scheduledEndTime(LocalTime.of(11, 0))
                .status(TaskStatus.MISSED)
                .notes("Focused work")
                .build();

        String customTemplate = "Alert: {taskName} on {taskDate} [{startTime} - {endTime}]. Category: {category}, Status: {status}. Info: {description}";

        String resolved = engine.replacePlaceholders(customTemplate, task);

        assertEquals("Alert: Deep Coding on 11 November 2026 [9:00 AM - 11:00 AM]. Category: Work, Status: MISSED. Info: Build notification template engine", resolved);
    }

    @Test
    void testTemplateValidationRejectsUnsupportedPlaceholders() {
        String invalidTemplate = "Hello {taskName}, your priority is {unsupportedField}!";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                engine.validateTemplate(invalidTemplate));

        assertTrue(ex.getMessage().contains("Unsupported placeholder: {unsupportedField}"));
    }

    @Test
    void testTemplateValidationRejectsExcessiveLength() {
        String hugeTemplate = "a".repeat(1001);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                engine.validateTemplate(hugeTemplate));

        assertTrue(ex.getMessage().contains("maximum allowed length"));
    }

    @Test
    void testTemplateValidationAcceptsValidPlaceholders() {
        String validTemplate = "Task: {taskName} on {taskDate} from {startTime} to {endTime} ({category}, {status}) - {description}";
        assertDoesNotThrow(() -> engine.validateTemplate(validTemplate));
    }

    @Test
    void testEventSpecificTemplates() {
        Activity activity = Activity.builder()
                .title("Yoga Routine")
                .category("Health")
                .startTime(LocalTime.of(6, 30))
                .endTime(LocalTime.of(7, 15))
                .build();

        TaskOccurrence task = TaskOccurrence.builder()
                .activity(activity)
                .occurrenceDate(LocalDate.of(2026, 11, 12))
                .scheduledStartTime(LocalTime.of(6, 30))
                .scheduledEndTime(LocalTime.of(7, 15))
                .status(TaskStatus.PENDING)
                .build();

        // 1. Upcoming reminder
        String upcomingMsg = engine.resolveMessage(null, task, NotificationEventType.UPCOMING_REMINDER, NotificationChannel.EMAIL);
        assertTrue(upcomingMsg.contains("Yoga Routine"));
        assertTrue(upcomingMsg.contains("6:30 AM"));
        assertTrue(upcomingMsg.contains("scheduled to start"));

        // 2. Completed
        task.setStatus(TaskStatus.COMPLETED);
        String completedMsg = engine.resolveMessage(null, task, NotificationEventType.TASK_COMPLETED, NotificationChannel.EMAIL);
        assertTrue(completedMsg.contains("Great job"));
        assertTrue(completedMsg.contains("Yoga Routine"));

        // 3. Late Completed
        task.setStatus(TaskStatus.LATE_COMPLETED);
        String lateMsg = engine.resolveMessage(null, task, NotificationEventType.LATE_COMPLETED, NotificationChannel.EMAIL);
        assertTrue(lateMsg.contains("Well done"));
        assertTrue(lateMsg.contains("later than scheduled"));
    }

    @Test
    void testBuildHtmlEmailContainsEssentialHtmlElementsAndLinks() {
        Activity activity = Activity.builder()
                .title("Reading a book")
                .category("Personal Development")
                .startTime(LocalTime.of(20, 0))
                .endTime(LocalTime.of(20, 30))
                .build();

        TaskOccurrence task = TaskOccurrence.builder()
                .activity(activity)
                .occurrenceDate(LocalDate.of(2026, 11, 13))
                .scheduledStartTime(LocalTime.of(20, 0))
                .scheduledEndTime(LocalTime.of(20, 30))
                .status(TaskStatus.MISSED)
                .build();

        String html = engine.buildHtmlEmail(task, NotificationEventType.TASK_MISSED, null, "Manu", "http://localhost:5173", 5L, 1L, 83.3);

        assertTrue(html.contains("<!DOCTYPE html>"), "Must be a complete HTML document");
        assertTrue(html.contains("Hey Manu!"), "Must contain personalized greeting");
        assertTrue(html.contains("Reading a book"), "Must contain task title");
        assertTrue(html.contains("Personal Development"), "Must contain task category");
        assertTrue(html.contains("8:00 PM – 8:30 PM"), "Must contain formatted time range");
        assertTrue(html.contains("83.3% completion rate"), "Must contain weekly consistency snapshot");
        assertTrue(html.contains("http://localhost:5173/dashboard"), "Must contain action link to dashboard");
        assertTrue(html.contains("http://localhost:5173/schedules"), "Must contain action link to schedules");
    }

    @Test
    void testSubjectResolutionIsTaskSpecificAndCatchy() {
        Activity reading = Activity.builder().title("Reading a book").startTime(LocalTime.of(20, 0)).endTime(LocalTime.of(20, 30)).build();
        TaskOccurrence taskReading = TaskOccurrence.builder().activity(reading).build();
        assertEquals("LifeGrid – You missed your Reading a book session!", engine.resolveSubject(taskReading, NotificationEventType.TASK_MISSED));

        Activity exercise = Activity.builder().title("Morning Exercise").startTime(LocalTime.of(7, 0)).endTime(LocalTime.of(7, 45)).build();
        TaskOccurrence taskExercise = TaskOccurrence.builder().activity(exercise).build();
        assertEquals("LifeGrid – Your scheduled Morning Exercise activity was missed", engine.resolveSubject(taskExercise, NotificationEventType.TASK_MISSED));
    }
}
