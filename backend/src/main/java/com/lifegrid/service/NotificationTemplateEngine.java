package com.lifegrid.service;

import com.lifegrid.model.TaskOccurrence;
import com.lifegrid.model.enums.NotificationChannel;
import com.lifegrid.model.enums.NotificationEventType;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class NotificationTemplateEngine {

    public static final Set<String> SUPPORTED_PLACEHOLDERS = Set.of(
            "taskName",
            "taskDate",
            "startTime",
            "endTime",
            "category",
            "status",
            "description"
    );

    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\{([a-zA-Z0-9_]+)\\}");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);

    /**
     * Validates that custom templates contain only supported placeholders and don't exceed max length.
     */
    public void validateTemplate(String template) {
        if (template == null || template.isBlank()) {
            return;
        }

        if (template.length() > 1000) {
            throw new IllegalArgumentException("Template exceeds maximum allowed length of 1000 characters");
        }

        Matcher matcher = PLACEHOLDER_PATTERN.matcher(template);
        while (matcher.find()) {
            String placeholder = matcher.group(1);
            if (!SUPPORTED_PLACEHOLDERS.contains(placeholder)) {
                throw new IllegalArgumentException("Unsupported placeholder: {" + placeholder + "}. " +
                        "Supported placeholders are: {taskName}, {taskDate}, {startTime}, {endTime}, {category}, {status}, {description}");
            }
        }
    }

    /**
     * Resolves the final notification message body dynamically using task occurrences and event types.
     */
    public String resolveMessage(String customTemplate, TaskOccurrence task, NotificationEventType eventType, NotificationChannel channel) {
        if (customTemplate != null && !customTemplate.isBlank()) {
            return replacePlaceholders(customTemplate, task);
        }
        return buildPlainTextEmail(task, eventType, null, null, "http://localhost:5173", null, null, null);
    }

    /**
     * Resolves email subject dynamically using task details.
     */
    public String resolveSubject(TaskOccurrence task, NotificationEventType eventType) {
        String taskName = task.getActivity().getTitle().trim();
        String lowerName = taskName.toLowerCase();

        return switch (eventType) {
            case TASK_MISSED -> {
                if (lowerName.contains("session") || lowerName.contains("activity")) {
                    yield "LifeGrid – You missed your " + taskName + "!";
                } else if (lowerName.contains("exercise") || lowerName.contains("workout") || lowerName.contains("fitness")) {
                    yield "LifeGrid – Your scheduled " + taskName + " activity was missed";
                } else {
                    yield "LifeGrid – You missed your " + taskName + " session!";
                }
            }
            case UPCOMING_REMINDER -> {
                String startTime = task.getScheduledStartTime() != null
                        ? task.getScheduledStartTime().format(TIME_FORMATTER)
                        : "";
                yield "LifeGrid – Reminder: " + taskName + " starts at " + startTime;
            }
            case TASK_COMPLETED -> "LifeGrid – Great job! " + taskName + " completed";
            case LATE_COMPLETED -> "LifeGrid – Well done! " + taskName + " completed (Late)";
            case TEST -> "LifeGrid – Email Notification System Test";
        };
    }

    /**
     * Replaces standard placeholders in custom templates.
     */
    public String replacePlaceholders(String template, TaskOccurrence task) {
        if (template == null) return "";

        String taskName = task.getActivity().getTitle();
        String taskDate = task.getOccurrenceDate() != null ? task.getOccurrenceDate().format(DATE_FORMATTER) : "";
        String startTime = task.getScheduledStartTime() != null ? task.getScheduledStartTime().format(TIME_FORMATTER) : "";
        String endTime = task.getScheduledEndTime() != null ? task.getScheduledEndTime().format(TIME_FORMATTER) : "";
        String category = task.getActivity().getCategory() != null && !task.getActivity().getCategory().isBlank()
                ? task.getActivity().getCategory()
                : "General";
        String status = task.getStatus() != null ? task.getStatus().name() : "PENDING";
        String description = task.getActivity().getDescription() != null && !task.getActivity().getDescription().isBlank()
                ? task.getActivity().getDescription()
                : (task.getNotes() != null && !task.getNotes().isBlank() ? task.getNotes() : "No extra description provided.");

        return template
                .replace("{taskName}", taskName)
                .replace("{taskDate}", taskDate)
                .replace("{startTime}", startTime)
                .replace("{endTime}", endTime)
                .replace("{category}", category)
                .replace("{status}", status)
                .replace("{description}", description);
    }

    /**
     * Builds category-tailored encouragement.
     */
    public String resolveCategoryEncouragement(String category) {
        if (category == null) category = "General";
        String cat = category.toLowerCase().trim();

        if (cat.contains("study") || cat.contains("read") || cat.contains("learn") || cat.contains("book")) {
            return "Consistency is built one chapter at a time. Even a brief 10-minute session today keeps the momentum alive!";
        } else if (cat.contains("health") || cat.contains("fitness") || cat.contains("gym") || cat.contains("cardio") || cat.contains("workout")) {
            return "Your body appreciates every bit of effort. A quick stretch or brisk walk can easily turn the day around!";
        } else if (cat.contains("work") || cat.contains("code") || cat.contains("project") || cat.contains("engineering")) {
            return "Deep focus takes practice. Take a short breather, reset your priorities, and conquer your next scheduled block.";
        } else if (cat.contains("routine") || cat.contains("habit") || cat.contains("personal")) {
            return "Missing one session doesn't erase your dedication. Stay patient with yourself—small daily steps lead to massive improvements!";
        } else {
            return "Don't worry! Missing one session doesn't mean losing your progress. Stay consistent and keep moving forward.";
        }
    }

    /**
     * Builds a comprehensive, personalized plain-text email with task details,
     * category-specific encouragement, progress awareness, and actionable links.
     */
    public String buildPlainTextEmail(TaskOccurrence task,
                                      NotificationEventType eventType,
                                      String customTemplate,
                                      String userName,
                                      String frontendUrl,
                                      Long completedThisWeek,
                                      Long missedThisWeek,
                                      Double weeklyRate) {
        String taskName = task.getActivity().getTitle();
        String taskDate = task.getOccurrenceDate() != null ? task.getOccurrenceDate().format(DATE_FORMATTER) : "Today";
        String startTime = task.getScheduledStartTime() != null ? task.getScheduledStartTime().format(TIME_FORMATTER) : "";
        String endTime = task.getScheduledEndTime() != null ? task.getScheduledEndTime().format(TIME_FORMATTER) : "";
        String category = task.getActivity().getCategory() != null && !task.getActivity().getCategory().isBlank()
                ? task.getActivity().getCategory()
                : "Personal Development";
        String status = task.getStatus() != null ? task.getStatus().name() : "MISSED";

        String greeting = (userName != null && !userName.isBlank()) ? "Hey " + userName + "!" : "Hey there!";
        String encouragement = resolveCategoryEncouragement(category);

        StringBuilder sb = new StringBuilder();
        sb.append(greeting).append("\n\n");

        if (customTemplate != null && !customTemplate.isBlank()) {
            sb.append(replacePlaceholders(customTemplate, task)).append("\n\n");
        } else {
            if (eventType == NotificationEventType.TASK_MISSED) {
                sb.append("Looks like you missed your scheduled activity: ").append(taskName).append(".\n\n");
                sb.append("You planned to complete it today (").append(taskDate).append(") between ")
                        .append(startTime).append(" and ").append(endTime)
                        .append(", but it wasn't marked as completed before the deadline.\n\n");
                sb.append(encouragement).append("\n\n");
                sb.append("Here are a few suggestions:\n");
                sb.append("  • Try completing a shorter session now if you still have time.\n");
                sb.append("  • Plan and schedule your next session in advance.\n");
                sb.append("  • Mark your task as completed when you finish it.\n\n");
            } else if (eventType == NotificationEventType.UPCOMING_REMINDER) {
                sb.append("Hey! Your ").append(taskName).append(" session is scheduled to start at ")
                        .append(startTime).append(" on ").append(taskDate).append(". Get ready!\n\n");
                sb.append("Take a moment to prepare and eliminate distractions!\n\n");
            } else if (eventType == NotificationEventType.TASK_COMPLETED) {
                sb.append("Great job! You successfully completed your ").append(taskName)
                        .append(" session on ").append(taskDate).append(".\n\n");
                sb.append("Celebrate the win and keep your consistency streak strong!\n\n");
            } else if (eventType == NotificationEventType.LATE_COMPLETED) {
                sb.append("Well done! You completed ").append(taskName)
                        .append(", even though it was later than scheduled. Consistency matters!\n\n");
                sb.append("Finishing late is always better than not finishing at all. Consistency counts!\n\n");
            }
        }

        sb.append("Activity Details:\n");
        sb.append("  Activity: ").append(taskName).append("\n");
        sb.append("  Category: ").append(category).append("\n");
        sb.append("  Scheduled Date: ").append(taskDate).append("\n");
        sb.append("  Scheduled Time: ").append(startTime).append(" – ").append(endTime).append("\n");
        sb.append("  Status: ").append(status).append("\n\n");

        if (completedThisWeek != null && weeklyRate != null && (completedThisWeek > 0 || (missedThisWeek != null && missedThisWeek > 0))) {
            sb.append("Your Weekly Progress:\n");
            sb.append("  Completed this week: ").append(completedThisWeek).append("\n");
            if (missedThisWeek != null) {
                sb.append("  Missed this week: ").append(missedThisWeek).append("\n");
            }
            sb.append("  Completion rate: ").append(weeklyRate).append("%\n\n");
        }

        if (frontendUrl != null && !frontendUrl.isBlank()) {
            sb.append("Quick Actions:\n");
            sb.append("  Dashboard: ").append(frontendUrl).append("/dashboard\n");
            sb.append("  Schedules: ").append(frontendUrl).append("/schedules\n");
            sb.append("  Notification Center: ").append(frontendUrl).append("/notifications\n\n");
        }

        sb.append("Stay consistent. Small steps lead to big improvements!\n\n");
        sb.append("Regards,\n");
        sb.append("LifeGrid – Your Productivity Assistant\n");

        return sb.toString();
    }

    /**
     * Builds an interactive, responsive HTML email layout designed for Gmail, Apple Mail, and mobile clients.
     */
    public String buildHtmlEmail(TaskOccurrence task,
                                 NotificationEventType eventType,
                                 String customTemplate,
                                 String userName,
                                 String frontendUrl,
                                 Long completedThisWeek,
                                 Long missedThisWeek,
                                 Double weeklyRate) {
        String taskName = task.getActivity().getTitle();
        String taskDate = task.getOccurrenceDate() != null ? task.getOccurrenceDate().format(DATE_FORMATTER) : "Today";
        String startTime = task.getScheduledStartTime() != null ? task.getScheduledStartTime().format(TIME_FORMATTER) : "";
        String endTime = task.getScheduledEndTime() != null ? task.getScheduledEndTime().format(TIME_FORMATTER) : "";
        String category = task.getActivity().getCategory() != null && !task.getActivity().getCategory().isBlank()
                ? task.getActivity().getCategory()
                : "Personal Development";
        String status = task.getStatus() != null ? task.getStatus().name() : "MISSED";

        String greeting = (userName != null && !userName.isBlank()) ? "Hey " + userName + "!" : "Hey there!";
        String encouragement = resolveCategoryEncouragement(category);
        String baseUrl = (frontendUrl != null && !frontendUrl.isBlank()) ? frontendUrl : "http://localhost:5173";

        String statusBadgeBg = "MISSED".equals(status) ? "#fef2f2" : "#f0fdf4";
        String statusBadgeColor = "MISSED".equals(status) ? "#b91c1c" : "#15803d";
        String statusBadgeBorder = "MISSED".equals(status) ? "#fecaca" : "#bbf7d0";

        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>\n");
        html.append("<html lang=\"en\">\n");
        html.append("<head>\n");
        html.append("<meta charset=\"UTF-8\">\n");
        html.append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n");
        html.append("<title>LifeGrid Notification</title>\n");
        html.append("</head>\n");
        html.append("<body style=\"margin:0;padding:0;background-color:#0f172a;font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,Helvetica,Arial,sans-serif;color:#334155;\">\n");

        html.append("<table role=\"presentation\" width=\"100%\" border=\"0\" cellspacing=\"0\" cellpadding=\"0\" style=\"background-color:#0f172a;padding:32px 16px;\">\n");
        html.append("<tr><td align=\"center\">\n");

        // Main Card
        html.append("<table role=\"presentation\" width=\"100%\" border=\"0\" cellspacing=\"0\" cellpadding=\"0\" style=\"max-width:580px;background-color:#ffffff;border-radius:16px;overflow:hidden;box-shadow:0 10px 25px rgba(0,0,0,0.3);\">\n");

        // Header with gradient bar
        html.append("<tr><td style=\"background:linear-gradient(135deg, #0ea5e9 0%, #6366f1 100%);padding:28px 32px;text-align:left;\">\n");
        html.append("<table width=\"100%\" border=\"0\" cellspacing=\"0\" cellpadding=\"0\"><tr>\n");
        html.append("<td>\n");
        html.append("<span style=\"font-size:22px;font-weight:800;color:#ffffff;letter-spacing:-0.5px;\">LifeGrid</span>\n");
        html.append("<span style=\"display:block;font-size:12px;color:#e0f2fe;margin-top:2px;letter-spacing:0.5px;text-transform:uppercase;\">Your Productivity Assistant</span>\n");
        html.append("</td>\n");
        html.append("<td align=\"right\">\n");
        html.append("<span style=\"background-color:rgba(255,255,255,0.2);color:#ffffff;font-size:11px;font-weight:700;padding:4px 10px;border-radius:20px;\">").append(category).append("</span>\n");
        html.append("</td>\n");
        html.append("</tr></table>\n");
        html.append("</td></tr>\n");

        // Content Body
        html.append("<tr><td style=\"padding:32px;\">\n");

        // Greeting
        html.append("<h2 style=\"margin:0 0 16px 0;font-size:20px;font-weight:700;color:#0f172a;\">").append(greeting).append("</h2>\n");

        if (customTemplate != null && !customTemplate.isBlank()) {
            html.append("<p style=\"margin:0 0 20px 0;font-size:15px;line-height:1.6;color:#334155;\">")
                    .append(replacePlaceholders(customTemplate, task)).append("</p>\n");
        } else {
            if (eventType == NotificationEventType.TASK_MISSED) {
                html.append("<p style=\"margin:0 0 12px 0;font-size:15px;line-height:1.6;color:#334155;\">\n");
                html.append("Looks like you missed your scheduled activity: <strong style=\"color:#0ea5e9;\">").append(taskName).append("</strong>.\n");
                html.append("</p>\n");

                html.append("<p style=\"margin:0 0 16px 0;font-size:14px;line-height:1.6;color:#64748b;\">\n");
                html.append("Your session was scheduled for <strong>").append(startTime).append(" to ").append(endTime).append("</strong> today (").append(taskDate).append("), but it wasn't marked as completed before the deadline.\n");
                html.append("</p>\n");

                html.append("<div style=\"background-color:#f8fafc;border-left:4px solid #0ea5e9;padding:12px 16px;border-radius:0 8px 8px 0;margin:0 0 24px 0;\">\n");
                html.append("<p style=\"margin:0;font-size:13px;line-height:1.5;color:#475569;\"><strong>Friendly reminder:</strong> ").append(encouragement).append("</p>\n");
                html.append("</div>\n");
            } else if (eventType == NotificationEventType.UPCOMING_REMINDER) {
                html.append("<p style=\"margin:0 0 16px 0;font-size:15px;line-height:1.6;color:#334155;\">\n");
                html.append("Your upcoming routine <strong style=\"color:#0ea5e9;\">").append(taskName).append("</strong> is scheduled to start in a few minutes at <strong>").append(startTime).append("</strong>.\n");
                html.append("</p>\n");
            } else if (eventType == NotificationEventType.TASK_COMPLETED) {
                html.append("<p style=\"margin:0 0 16px 0;font-size:15px;line-height:1.6;color:#334155;\">\n");
                html.append("Great job! You completed <strong style=\"color:#10b981;\">").append(taskName).append("</strong> today. Keep the momentum going!\n");
                html.append("</p>\n");
            } else if (eventType == NotificationEventType.LATE_COMPLETED) {
                html.append("<p style=\"margin:0 0 16px 0;font-size:15px;line-height:1.6;color:#334155;\">\n");
                html.append("Well done! You completed <strong style=\"color:#6366f1;\">").append(taskName).append("</strong>. Completing it late is a victory for consistency!\n");
                html.append("</p>\n");
            }
        }

        // Activity Details Box
        html.append("<div style=\"background-color:#f1f5f9;border:1px solid #e2e8f0;border-radius:12px;padding:20px;margin-bottom:24px;\">\n");
        html.append("<span style=\"display:block;font-size:11px;font-weight:700;color:#64748b;text-transform:uppercase;letter-spacing:0.5px;margin-bottom:12px;\">Activity Details</span>\n");
        html.append("<table width=\"100%\" border=\"0\" cellspacing=\"0\" cellpadding=\"4\" style=\"font-size:13px;\">\n");
        html.append("<tr><td style=\"color:#64748b;width:120px;\">Activity</td><td style=\"color:#0f172a;font-weight:600;\">").append(taskName).append("</td></tr>\n");
        html.append("<tr><td style=\"color:#64748b;\">Category</td><td style=\"color:#0f172a;\">").append(category).append("</td></tr>\n");
        html.append("<tr><td style=\"color:#64748b;\">Scheduled Date</td><td style=\"color:#0f172a;\">").append(taskDate).append("</td></tr>\n");
        html.append("<tr><td style=\"color:#64748b;\">Scheduled Time</td><td style=\"color:#0f172a;\">").append(startTime).append(" – ").append(endTime).append("</td></tr>\n");
        html.append("<tr><td style=\"color:#64748b;\">Status</td><td><span style=\"display:inline-block;padding:2px 8px;border-radius:6px;font-size:11px;font-weight:700;background-color:").append(statusBadgeBg).append(";color:").append(statusBadgeColor).append(";border:1px solid ").append(statusBadgeBorder).append(";\">").append(status).append("</span></td></tr>\n");
        html.append("</table>\n");
        html.append("</div>\n");

        // Progress Context (Optional)
        if (completedThisWeek != null && weeklyRate != null && (completedThisWeek > 0 || (missedThisWeek != null && missedThisWeek > 0))) {
            html.append("<div style=\"background-color:#ecfdf5;border:1px solid #a7f3d0;border-radius:12px;padding:16px;margin-bottom:24px;\">\n");
            html.append("<span style=\"display:block;font-size:11px;font-weight:700;color:#047857;text-transform:uppercase;letter-spacing:0.5px;margin-bottom:6px;\">Weekly Consistency Snapshot</span>\n");
            html.append("<p style=\"margin:0;font-size:13px;color:#065f46;\">\n");
            html.append("You have completed <strong>").append(completedThisWeek).append(" activities</strong> this week with a <strong>").append(weeklyRate).append("% completion rate</strong>.");
            if (missedThisWeek != null && missedThisWeek > 0) {
                html.append(" (").append(missedThisWeek).append(" missed)");
            }
            html.append("</p>\n");
            html.append("</div>\n");
        }

        // Suggestions
        if (eventType == NotificationEventType.TASK_MISSED) {
            html.append("<div style=\"margin-bottom:28px;\">\n");
            html.append("<span style=\"display:block;font-size:13px;font-weight:700;color:#0f172a;margin-bottom:8px;\">Next Actions:</span>\n");
            html.append("<ul style=\"margin:0;padding-left:18px;font-size:13px;color:#475569;line-height:1.6;\">\n");
            html.append("<li>Try completing a shorter session now if you have a few minutes.</li>\n");
            html.append("<li>Plan and adjust your upcoming routine in your schedule.</li>\n");
            html.append("<li>Mark your task complete in LifeGrid when finished.</li>\n");
            html.append("</ul>\n");
            html.append("</div>\n");
        }

        // Interactive Call-to-Action Buttons
        html.append("<div style=\"text-align:center;margin-bottom:24px;\">\n");
        html.append("<a href=\"").append(baseUrl).append("/dashboard\" style=\"display:inline-block;padding:12px 24px;background-color:#0ea5e9;color:#ffffff;text-decoration:none;border-radius:10px;font-size:13px;font-weight:700;margin-right:8px;box-shadow:0 4px 10px rgba(14,165,233,0.3);\">Open Dashboard</a>\n");
        html.append("<a href=\"").append(baseUrl).append("/schedules\" style=\"display:inline-block;padding:12px 20px;background-color:#f1f5f9;color:#334155;text-decoration:none;border-radius:10px;font-size:13px;font-weight:600;border:1px solid #cbd5e1;\">View Schedule</a>\n");
        html.append("</div>\n");

        html.append("</td></tr>\n");

        // Footer
        html.append("<tr><td style=\"background-color:#f8fafc;padding:20px 32px;border-top:1px solid #e2e8f0;text-align:center;\">\n");
        html.append("<p style=\"margin:0 0 6px 0;font-size:11px;color:#94a3b8;\">Sent automatically by LifeGrid Productivity Assistant • Timezone: Asia/Kolkata</p>\n");
        html.append("<p style=\"margin:0;font-size:11px;color:#94a3b8;\">Manage notification preferences at <a href=\"").append(baseUrl).append("/schedules\" style=\"color:#0ea5e9;text-decoration:none;\">LifeGrid Schedules</a></p>\n");
        html.append("</td></tr>\n");

        html.append("</table>\n");

        html.append("</td></tr></table>\n");
        html.append("</body>\n");
        html.append("</html>\n");

        return html.toString();
    }
}
