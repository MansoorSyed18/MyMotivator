# DailyTrack Project Audit & Architecture Overview

**Application Name:** DailyTrack - Personal Productivity & Schedule Tracking System  
**Audit Date:** November 14, 2026  
**Auditor:** Senior Full-Stack Architect & Security Engineer  
**Scope:** Complete frontend, backend, database, and functional workflow audit based on actual source code.

---

## 1. System Architecture Overview

DailyTrack is an enterprise-grade personal productivity and schedule execution platform built with a decoupled React frontend and a Java Spring Boot backend backed by MySQL 8.4.

```mermaid
flowchart TD
    subgraph Frontend ["React 18 Frontend (Port 5173)"]
        UI[Navbar, Dashboard, Schedules, Analytics, Notifications]
        AuthCtx[AuthContext - JWT in localStorage]
        Axios[Axios Client with Bearer Interceptor]
    end

    subgraph Backend ["Spring Boot 3.3.5 Backend (Port 8080)"]
        Sec[Spring Security Filter Chain & JWT Validator]
        Controllers[Auth, Activity, TaskOccurrence, Analytics, Notification Controllers]
        Services[UserService, ActivityService, TaskTrackingService, AnalyticsService, NotificationService]
        TplEngine[NotificationTemplateEngine - Dynamic Interpolation]
        Scheduler[ScheduledTaskChecker - @Scheduled fixedRate 60s]
    end

    subgraph DataStore ["MySQL 8.4 Database (Port 3306)"]
        Users[(users)]
        Activities[(activities)]
        Occurrences[(task_occurrences)]
        Logs[(notification_logs)]
    end

    subgraph External ["External Services"]
        Gmail[Google Gmail SMTP - smtp.gmail.com:587 TLS]
    end

    UI --> Axios
    Axios --> Sec
    Sec --> Controllers
    Controllers --> Services
    Services --> DataStore
    Scheduler --> Services
    Services --> TplEngine
    Services --> Gmail
```

---

## 2. Technology Stack & Component Inventory

### 2.1. Backend (`dailytrack-backend`)
- **Framework:** Spring Boot 3.3.5 on Java 21 / 27 (Oracle JDK 27).
- **Persistence:** Spring Data JPA with Hibernate 6.5 (`ddl-auto=update`).
- **Database Driver:** MySQL Connector/J 8.3 (`com.mysql.cj.jdbc.Driver`).
- **Connection Pool:** HikariCP (`HikariPool-1`).
- **Security:** Spring Security 6.3 with stateless `SessionCreationPolicy.STATELESS`.
- **Token Security:** JJWT (`io.jsonwebtoken` 0.11.5) with HMAC-SHA256 (`Keys.hmacShaKeyFor`).
- **Password Encryption:** BCrypt (`BCryptPasswordEncoder`, strength 10).
- **Mailing:** Spring Boot Starter Mail (`JavaMailSenderImpl`) via Gmail SMTP (`smtp.gmail.com:587`, TLS enabled).
- **Timezone Enforcement:** Strict `Asia/Kolkata` enforced in `@PostConstruct` of `DailyTrackApplication`, Jackson date serializers, and database URL (`serverTimezone=Asia/Kolkata`).

### 2.2. Frontend (`frontend`)
- **Framework:** React 18.3 with Vite 8.3.
- **Styling:** Tailwind CSS v3 with PostCSS and dark mode palette.
- **Routing:** React Router DOM v6 with `ProtectedRoute` guards.
- **Charts:** Recharts v2 (BarChart, ResponsiveContainer, Cell, Tooltip).
- **Icons:** Lucide React (feather-style modern icons).
- **HTTP Client:** Axios with JWT request interceptor (`dailytrack_token`).
- **Real-Time Digital Clock:** Navbar clock updating every 1,000ms in `Asia/Kolkata` locale.

---

## 3. Database Schema & Entity Relationships

The MySQL database schema (`dailytrack`) contains four core tables with strictly enforced foreign key relationships and index structures:

```mermaid
erDiagram
    users ||--o{ activities : "owns (user_id)"
    users ||--o{ task_occurrences : "tracks (user_id)"
    users ||--o{ notification_logs : "receives (user_id)"
    activities ||--o{ task_occurrences : "generates (activity_id)"
    activities ||--o{ notification_logs : "triggers (activity_id)"
    task_occurrences ||--o{ notification_logs : "alerts (task_occurrence_id)"

    users {
        bigint id PK
        varchar username UK
        varchar email UK
        varchar password
        varchar notification_email
        datetime created_at
        datetime updated_at
    }

    activities {
        bigint id PK
        bigint user_id FK
        varchar title
        varchar description
        varchar category
        varchar priority
        varchar schedule_type
        varchar days_of_week
        time start_time
        time end_time
        date start_date
        date end_date
        bit email_alert
        varchar email_recipient_type
        varchar custom_recipient_email
        bit notify_on_missed
        bit notify_on_upcoming
        bit notify_on_completion
        bit notify_on_late_completion
        int reminder_minutes_before
        text custom_missed_template
        text custom_upcoming_template
        text custom_completed_template
        text custom_late_template
        bit active
        datetime created_at
        datetime updated_at
    }

    task_occurrences {
        bigint id PK
        bigint user_id FK
        bigint activity_id FK
        date occurrence_date
        time scheduled_start_time
        time scheduled_end_time
        varchar status
        datetime completed_at
        varchar notes
        bit missed_alert_sent
        bit reminder_alert_sent
        bit completion_alert_sent
        bit late_completion_alert_sent
        datetime created_at
        datetime updated_at
    }

    notification_logs {
        bigint id PK
        bigint user_id FK
        bigint activity_id FK
        bigint task_occurrence_id FK
        varchar channel
        varchar event_type
        varchar recipient
        varchar recipient_type
        varchar title
        varchar task_name
        text message
        varchar status
        varchar delivery_status
        varchar failure_reason
        datetime sent_at
    }
```

### Key Schema Characteristics
1. **Indexes:**
   - `idx_user_date` on `task_occurrences(user_id, occurrenceDate)` for efficient daily dashboard and weekly analytics queries.
   - `idx_status` on `task_occurrences(status)` for high-performance background scheduler scans.
2. **Soft-Delete Integrity:**
   - When an activity is deactivated (`DELETE /api/activities/{id}`), `Activity.active` is set to `false`.
   - The row is **never dropped** from MySQL. This preserves historical occurrence records, past completion timestamps, and longitudinal weekly analytics intact.
3. **Idempotency Flags:**
   - `TaskOccurrence` maintains boolean alert flags (`missedAlertSent`, `reminderAlertSent`, `completionAlertSent`, `lateCompletionAlertSent`) that guarantee notifications are dispatched exactly once even if the 60-second scheduler evaluates an overdue task repeatedly.

---

## 4. End-to-End Functional Workflow Traces

### Workflow 1: User Registration & Login
1. Client posts `{ username, email, password }` to `POST /api/auth/register`.
2. `UserService` validates uniqueness of username and email, hashes password with BCrypt (10 rounds), sets `notificationEmail = email`, and saves to `users`.
3. Login posts `{ usernameOrEmail, password }` to `POST /api/auth/login`.
4. AuthenticationManager verifies credentials; `JwtTokenProvider` signs an HMAC-SHA256 JWT containing username and expiration (24h).
5. Frontend stores token and user object in `localStorage` (`dailytrack_token`, `dailytrack_user`) and Axios attaches `Authorization: Bearer <token>` to all future requests.

### Workflow 2: Schedule Creation & Recipient Validation
1. Client submits activity form to `POST /api/activities`.
2. `ActivityService` validates:
   - `title` is non-empty.
   - `startTime` and `endTime` are valid, and `endTime > startTime`.
   - If `scheduleType == TEMPORARY`, `startDate` and `endDate` are required and `endDate >= startDate`.
   - If `emailAlert == true` and `emailRecipientType == CUSTOM`, `customRecipientEmail` must match RFC-5322 email regex.
   - Any custom message templates are checked for valid placeholders (`{taskName}`, `{taskDate}`, `{startTime}`, `{endTime}`, `{category}`, `{status}`, `{description}`) and <1000 char length.
3. Saves `Activity` with `active = true`.
4. **Immediate Occurrence Generation:** `ActivityService` checks if the activity is applicable for today's date in `Asia/Kolkata`. If yes, it immediately generates a `PENDING` `TaskOccurrence` in MySQL so today's schedule is active without waiting for midnight.

### Workflow 3: Schedule Modification
1. Client submits updated fields to `PUT /api/activities/{id}`.
2. `ActivityService` validates timing, templates, and recipient format.
3. Updates mutable fields while preserving immutable identity, owner `User`, and `createdAt` timestamp.
4. Existing historical occurrences for past dates remain unchanged.

### Workflow 4: Fixed Weekly Schedule Processing
- Defined with recurring days (e.g. `MONDAY,WEDNESDAY,FRIDAY`).
- `Activity.daysOfWeek` stores comma-delimited string of active day names.
- When `TaskTrackingService.generateOccurrencesForDate(user, date)` runs, it checks whether `date.getDayOfWeek().name()` is in `daysOfWeek`. If true, an occurrence is instantiated.

### Workflow 5: Customizable Schedule Processing
- Dynamic schedule type where the user can pick arbitrary non-consecutive days of the week.
- Evaluated identically to weekly schedules against `daysOfWeek`.

### Workflow 6: Temporary Schedule Processing
- Bounded by `startDate` and `endDate`.
- `ActivityService.shouldGenerateOccurrence` validates that `!date.isBefore(startDate) && !date.isAfter(endDate)`.
- If outside this window, no occurrence is generated.

### Workflow 7: Automatic Occurrence Generation
- Occurrences are generated on-demand and on schedule:
  1. **On Activity Creation:** Immediately creates today's occurrence if applicable.
  2. **On Dashboard View (`GET /api/tasks?date=YYYY-MM-DD`):** Instantiates any missing occurrences for the requested date.
  3. **On Weekly Analytics View (`GET /api/analytics/weekly`):** Loops from Monday through Sunday, pre-generating all 7 days of occurrences for active routines.
  4. **Duplicate Prevention:** Checked via `taskOccurrenceRepository.existsByUserAndActivityAndOccurrenceDate(user, activity, date)` before any `INSERT`.

### Workflow 8: Occurrence Status Transitions & Auto-Missed Detection
```mermaid
stateDiagram-v2
    [*] --> PENDING : Generated for scheduled date
    PENDING --> COMPLETED : Marked complete on or before endTime
    PENDING --> MISSED : Scheduled endTime passes (Auto-detected by Scheduler)
    MISSED --> LATE_COMPLETED : User completes overdue task later
    COMPLETED --> [*]
    LATE_COMPLETED --> [*]
```
- **Automatic Missed Detection:**
  - Scheduled background runner `ScheduledTaskChecker` runs every 60 seconds.
  - Queries `TaskOccurrenceRepository.findOverduePendingTasks(nowTime, today, KOLKATA_ZONE)`.
  - Also queries all pending tasks with `occurrenceDate < today`.
  - Sets `status = TaskStatus.MISSED` and calls `NotificationService.sendTaskNotification(task, TASK_MISSED)`.

### Workflow 9: Late Completion
- If a user completes a task after it has been marked `MISSED`, they click "Complete Late" in the UI.
- Calls `PATCH /api/tasks/{id}/status?status=COMPLETED`.
- `TaskTrackingService.markTaskStatus` detects that `existingStatus == TaskStatus.MISSED`, and therefore promotes it to `TaskStatus.LATE_COMPLETED` with `completedAt = LocalDateTime.now()`.
- Analytics engines count `LATE_COMPLETED` toward the user's completed tasks and completion percentage.

### Workflow 10: Task Notes & Reflections
- Client calls `PATCH /api/tasks/{id}/notes` with `{ notes: "Completed 3 sets of bench press" }`.
- Persisted to `TaskOccurrence.notes` (up to 500 characters) and displayed in Dashboard checklist.

### Workflow 11: Historical Data Retrieval & Analytics Engine
- `AnalyticsService` calculates:
  - Daily KPIs: Total, Completed, Pending, Missed, Completion Rate.
  - Upcoming Activities: Pending tasks sorted by start time where `endTime > now`.
  - Weekly 7-Day Analytics: Daily task counts, daily completion percentages, most productive day, least productive day.
  - Category Breakdown: Distribution across Work, Study, Health, Routine, Personal.
  - Smart Heuristic Coaching Feedback: Actionable advice derived from completion thresholds (>80% excellent, 50-80% good with weekend reminder, <50% warning).

### Workflow 12: Automated Gmail Notification Generation & Delivery
1. Triggered on `TASK_MISSED`, `UPCOMING_REMINDER`, `TASK_COMPLETED`, or `LATE_COMPLETED`.
2. **Recipient Resolution:**
   - If `activity.emailRecipientType == "CUSTOM"` and valid `customRecipientEmail` exists, routes to custom email.
   - If `COMMON`, dynamically resolves `user.getEffectiveNotificationEmail()` (uses `user.notificationEmail` with fallback to `user.email`).
3. **Idempotency Gate:** Checks `task.isMissedAlertSent()`. If true, exits immediately without sending.
4. **Content Generation (`NotificationTemplateEngine`):**
   - Resolves dynamic subject line: `DailyTrack – You missed your {taskName} session!`.
   - Generates personalized greeting: `Hey {name}!`.
   - Formats task summary table: Activity, Category, Date, Scheduled Time, Status.
   - Injects category encouragement (e.g. Study -> Focus on learning consistency).
   - Queries database for live weekly completion snapshot (e.g. 12 completed, 80% completion rate).
   - Generates interactive HTML buttons linking to `${app.frontend.url}/dashboard` and `/schedules`.
   - Generates clean plain-text alternative.
5. **SMTP Hand-off:** Constructs `MimeMessage` via `MimeMessageHelper(multipart=true)`. Sends through `JavaMailSender` to Google Gmail SMTP (`smtp.gmail.com:587`).
6. **Audit Trail:** Persists record to `notification_logs` with masked email (`m***d@gmail.com`), delivery status (`SENT_TO_PROVIDER`), and sets `task.setMissedAlertSent(true)`.

---

## 5. Critical Preservation Directives

To guarantee system stability, the following existing modules and architectural components **must remain untouched**:
1. **Authentication & JWT**:
   - `JwtTokenProvider`, `JwtAuthenticationFilter`, `SecurityConfig`, password hashing (BCrypt) must not be modified.
2. **Task Occurrence Lifecycle & Time Engine**:
   - The status lifecycle (`PENDING`, `COMPLETED`, `MISSED`, `LATE_COMPLETED`) must not be changed.
   - The on-demand occurrence generator and 60-second background checker must remain intact.
   - The `Asia/Kolkata` timezone reference must be preserved across all date, time, and scheduling calculations.
3. **Automated Gmail SMTP Delivery**:
   - `NotificationService`, `NotificationTemplateEngine`, and Gmail credentials must continue operating without regression.
4. **Historical Database Records**:
   - Past records in `activities`, `task_occurrences`, and `notification_logs` must not be deleted or corrupted.
   - The soft-delete mechanism (`active = false`) must be preserved.
