# Feature Gap Analysis: Habitfy vs DailyTrack

**Reference Application:** [Habitfy](https://habitfy.in/)  
**Target Application:** DailyTrack (Personal Productivity & Schedule Tracking System)  
**Date:** November 14, 2026  
**Auditor:** Senior Software Architect, Product Analyst & Full-Stack Engineer

---

## 1. Architectural Alignment: Habitfy Concepts vs DailyTrack Core

Before evaluating missing features, we must establish a clear conceptual mapping between Habitfy's terminology and DailyTrack's advanced architecture.

```mermaid
flowchart LR
    subgraph Habitfy ["Habitfy Paradigm (Date-Only Tracking)"]
        H1["Habit (Daily, Weekly, Yearly)"]
        H2["Daily Goal (24h To-Do List)"]
        H3["Streak (Consecutive Check-ins)"]
        H4["Mood & Energy (1-10 Daily)"]
        H5["Notes & Reflections"]
    end

    subgraph DailyTrack ["DailyTrack Architecture (Execution Engine)"]
        D1["Activity (Schedule Template: Fixed, Custom, Temp)"]
        D2["TaskOccurrence (Instance: Time-Window, Status, Notes)"]
        D3["Background Scheduler (60s Overdue Checker)"]
        D4["Notification Engine (Gmail SMTP Multipart HTML)"]
        D5["Weekly Analytics (KPIs, Charts, Heuristic Advice)"]
    end

    H1 -.->|Maps to| D1
    H2 -.->|New lightweight entity linked to User| D2
    H3 -.->|Derived from| D2
    H4 -.->|New companion entity per date| D2
    H5 -.->|Extended to multi-horizon tables| D1
```

### Conceptual Clarifications
1. **Habit vs Schedule**:
   - In Habitfy, a "habit" is an untimed daily/weekly checkbox (e.g. "Did you drink water today?").
   - In DailyTrack, an "Activity / Schedule" is a structured routine with an exact time window (e.g. "08:00 to 08:30"), recurring days, and reminder policies.
   - **Architectural Solution**: A habit in DailyTrack can simply be represented as an Activity. For untimed habits, we can support an "All Day" or flexible time window (`00:00 - 23:59`) so that users can track both strict schedules (e.g. Meetings, Gym sessions) and untimed wellness habits (e.g. Drink 2.5L water) in one unified system.
2. **Task Occurrence vs Completion Record**:
   - DailyTrack's `TaskOccurrence` is already a sophisticated completion record featuring timestamps (`completedAt`), states (`PENDING`, `COMPLETED`, `MISSED`, `LATE_COMPLETED`), and reflections (`notes`).
   - Habitfy's daily matrix checkmarks directly correspond to setting `TaskOccurrence.status = COMPLETED`.
3. **24-Hour Day Goals vs Scheduled Routines**:
   - Habitfy features a dedicated `/goals/daily` module separate from recurring habits. It acts as a lightweight daily scratchpad that automatically resets at midnight.
   - Rather than forcing one-off ad-hoc tasks into the recurring `activities` table, DailyTrack should add a lightweight `daily_goals` entity that resets daily and archives past goals.
4. **Streak Calculation**:
   - Habitfy tracks consecutive days with completed habits (🔥 Day Streak).
   - DailyTrack currently tracks weekly completion rates but lacks a running daily streak counter and longest streak record.
5. **Mood & Energy Tracking**:
   - Habitfy captures a daily score (1–10) for Mood and Energy.
   - DailyTrack currently tracks task notes, but has no quantitative mood/energy logging or correlation views.

---

## 2. Comprehensive Feature Comparison Table

| Feature Category | Capability / Feature | Habitfy Status | DailyTrack Status | Classification | Required Action in DailyTrack |
|---|---|---|---|---|---|
| **1. Daily Tracking** | Date-based completion checkmark | Verified | Implemented via `TaskOccurrence` | **Already Implemented** | Retain existing occurrence tracking. |
| | Full-month daily matrix (Days 1–31) | Verified | Weekly view only | **Missing** | Add full-month grid view in Routines/Dashboard. |
| | Untimed / All-Day habits | Verified | Requires `startTime` & `endTime` | **Needs Improvement** | Allow optional all-day / flexible habit flag. |
| | 24-Hour Day Goals (scratchpad) | Verified | Missing (Only schedules exist) | **Missing** | Add lightweight `DailyGoal` module with midnight rollover. |
| **2. Weekly Tracking** | Multi-day weekly recurring habits | Verified | Implemented via `FIXED_WEEKLY` | **Already Implemented** | Retain existing weekly scheduling. |
| | 5-Week monthly band breakdown | Verified | Missing (DailyTrack uses Mon–Sun) | **Missing** | Add monthly 5-week breakdown view with donut charts. |
| | Weekly notes & reflections (W1–W5) | Verified | Missing (Only per-task notes exist) | **Missing** | Add weekly reflection entity/editor. |
| **3. Monthly & Yearly** | Monthly commitments (12-month checks) | Verified | Temporary schedules only | **Missing** | Add monthly recurring habit horizon. |
| | Yearly Goals & Targets (e.g. 8/12) | Verified | Missing | **Missing** | Add yearly goal entity with target counter and notes. |
| | 12-Month trend analytics | Verified | Weekly 7-day analytics only | **Missing** | Expand analytics engine to 12-month comparative trend. |
| | Annual review / reflection notes | Verified | Missing | **Missing** | Add annual reflection journal block. |
| **4. Streaks & Gamification**| Current Day Streak with fire (🔥) | Verified | Missing | **Missing** | Implement streak calculation engine (`user_streaks`). |
| | Longest Streak record | Verified | Missing | **Missing** | Persist and display all-time longest streak. |
| | Calendar activity heatmap (35/365 days)| Verified | Missing (Only bar chart exists) | **Missing** | Build GitHub-style visual contribution heatmap. |
| **5. Mood & Energy** | Daily Mood logging (1–10, 😊) | Verified | Missing | **Missing** | Add `mood_energy_logs` entity & 1–10 rating widget. |
| | Daily Energy logging (1–10, ⚡) | Verified | Missing | **Missing** | Add energy rating widget (1–10) in Dashboard. |
| | Visual Mood & Energy Map | Verified | Missing | **Missing** | Render monthly calendar colored by mood/energy score tiers. |
| | Mood vs Habit Correlation | Partially Verified | Missing | **Missing** | Correlate daily mood scores with habit completion rates. |
| **6. Paper Export** | A4 Landscape PDF Habit Sheet | Verified | Missing | **Missing** | Add PDF generator supporting account habits and custom sheets. |
| | Multiple PDF themes (Color, Classic, Pastel) | Verified | Missing | **Missing** | Support 3 visual themes for PDF exports. |
| **7. Notifications** | Automated SMTP Email Delivery | Not Available | Implemented (Gmail SMTP TLS) | **Already Implemented** | **CRITICAL:** Preserve existing working email system! |
| | Dynamic task-specific content | Not Available | Implemented (`NotificationTemplateEngine`) | **Already Implemented** | Retain existing dynamic template engine. |
| | Overdue missed-task background engine | Not Available | Implemented (`ScheduledTaskChecker` 60s)| **Already Implemented** | Retain background scheduler. |
| | Push / in-app notifications | Verified (Mobile)| Missing | **Optional** | Consider web push or in-app notification toasts. |
| **8. UI / UX & Account** | Dark Mode Theme | Verified | Implemented | **Already Implemented** | Retain current dark mode theme. |
| | Light Mode Theme & Toggle | Verified | Dark mode only | **Needs Improvement** | Add Tailwind light mode theme toggle in Navbar. |
| | Account Quota / Usage Meter | Verified (60 limit)| Unlimited | **Not Necessary** | Keep DailyTrack generous/unlimited for personal use. |
| | Pre-seeded starter habit templates | Verified (8 habits)| Blank dashboard on start | **Needs Improvement** | Provide optional starter habit templates on onboarding. |
| | In-app support / ticket center | Verified | Missing | **Optional / Nice-to-Have** | Simple feedback modal is sufficient. |

---

## 3. Detailed Gap Analysis by Domain

### Gap 1: Streak Tracking & Calendar Heatmap
- **Current DailyTrack State**: DailyTrack shows completion counts for today and a 7-day weekly bar chart. It does not compute consecutive days of habit adherence.
- **The Gap**: Users lose momentum when they cannot see continuous streaks. A Git-style activity heatmap provides immediate visual gratification and reinforces discipline.
- **Requirement**:
  - Automatically calculate consecutive days where at least 1 activity was marked `COMPLETED` or `LATE_COMPLETED`.
  - Calculate `currentStreak` and `longestStreak`.
  - Render a visual 35-day and 365-day activity density heatmap with color intensity levels (0%, 25%, 50%, 75%, 100%).

### Gap 2: Mood & Energy Tracking
- **Current DailyTrack State**: DailyTrack focuses purely on task execution and text notes.
- **The Gap**: Physical and emotional state directly dictates task adherence. Understanding whether burnout or low energy caused a missed activity is a key differentiator in modern productivity tools.
- **Requirement**:
  - A quick 1-click rating component (Mood 1–10, Energy 1–10) on the DailyTrack Dashboard.
  - A visual monthly Mood & Energy Map showing high/low energy trends.
  - Analytics showing average mood and average energy alongside weekly completion percentage.

### Gap 3: Multi-Horizon Planning (Weekly Bands, Monthly & Yearly Goals)
- **Current DailyTrack State**: DailyTrack handles daily routines (`FIXED_WEEKLY`, `CUSTOMIZABLE`, `TEMPORARY`). It has no mechanism for monthly milestones (e.g. "Run 50 km in November") or yearly targets (e.g. "Read 24 books in 2026").
- **The Gap**: High-performing users operate across multiple time horizons—daily habits roll up into weekly consistency, which builds toward yearly goals.
- **Requirement**:
  - Introduce **Yearly Goals** with a target count (e.g., Target: 12) and 12-month completion checkmarks.
  - Introduce **Weekly Bands** in the monthly view (Week 1 to Week 5) with weekly donut progress meters.

### Gap 4: Dedicated 24-Hour Day Goals (Lightweight Scratchpad)
- **Current DailyTrack State**: Every task must belong to a configured `Activity` with a start and end time.
- **The Gap**: Users often have 2 or 3 quick one-off errands for today that do not warrant creating a permanent recurring schedule (e.g. "Mail package", "Call bank").
- **Requirement**:
  - Add a lightweight `daily_goals` feature on the Dashboard.
  - Items can be quickly added with a title and checkbox.
  - Rollover: At 00:00 midnight in `Asia/Kolkata`, completed items are archived and unchecked items can be rolled over or reviewed.

### Gap 5: Multi-Horizon Reflections & Journaling
- **Current DailyTrack State**: DailyTrack only supports per-occurrence task notes (e.g. `TaskOccurrence.notes`).
- **The Gap**: No place exists for macro-reflections (e.g., "How did Week 2 of November go?", "What are my annual takeaways for 2026?").
- **Requirement**:
  - Add reflection text fields for weekly reviews and yearly reviews.

### Gap 6: Printable PDF Tracker Generator
- **Current DailyTrack State**: DailyTrack is 100% digital web-based.
- **The Gap**: Many productivity enthusiasts prefer physical paper tracking (bullet journals, fridge charts, desk planners) combined with digital dashboards.
- **Requirement**:
  - Client-side or server-side A4 landscape PDF generator that outputs user schedules/habits into printable monthly tracker sheets with theme options (*Color*, *Classic Monochrome*, *Pastel*).

### Gap 7: Light & Dark Theme Toggle
- **Current DailyTrack State**: Styled exclusively with dark slate/navy colors (`bg-slate-900`, `text-slate-100`).
- **The Gap**: Users in bright environments or who prefer paper-like aesthetics require a light mode option.
- **Requirement**:
  - Add Tailwind `darkMode: 'class'` support with a single-click sun/moon toggle in the Navbar, persisting preference in `localStorage`.

---

## 4. Architectural Integration Strategy: Preserving DailyTrack's Core

A critical architectural finding from this audit:
**DailyTrack MUST NOT replace its existing schedule architecture with Habitfy's flat checkbox model.**

DailyTrack's core strength is its **automated time-window execution engine**:
- It knows *when* an activity should occur (`08:00 - 08:30`).
- It automatically detects when an activity is overdue (`ScheduledTaskChecker` every 60s in `Asia/Kolkata`).
- It automatically marks tasks `MISSED`.
- It generates task-specific dynamic emails with Gmail SMTP.
- It supports `LATE_COMPLETED` for delayed accountability.

### How Habitfy Features Fit Non-Destructively into DailyTrack:
1. **Routines / Habits**:
   - `activities` and `task_occurrences` remain the backbone of recurring routines.
   - We simply add an optional `isAllDay` flag to `Activity` for habits that do not require an alert at a specific hour.
2. **Day Goals**:
   - Implemented via a separate, lightweight `daily_goals` table (`id`, `user_id`, `goal_date`, `title`, `completed`, `completed_at`, `notes`).
   - Does not clutter the schedule execution engine.
3. **Streaks & Heatmap**:
   - Calculated dynamically from existing `task_occurrences` records where `status IN ('COMPLETED', 'LATE_COMPLETED')`.
   - Stored in a lightweight `user_streaks` summary table for fast retrieval.
4. **Mood & Energy**:
   - Implemented via a separate `mood_energy_logs` table (`id`, `user_id`, `log_date`, `mood_score`, `energy_score`, `reflection_notes`).
   - Fully independent of task occurrences, allowing quick 1-click rating.
5. **PDF Export**:
   - Pure client-side or controller utility reading user active schedules and generating printable A4 landscape PDFs. Zero impact on existing databases.

---

## 5. Modules to Strictly Preserve (Zero Regression Policy)

The following components must remain 100% untouched and functional:
- `com.dailytrack.config.SecurityConfig`, `JwtTokenProvider`, `JwtAuthenticationFilter`.
- `com.dailytrack.service.UserService`, registration, login, and BCrypt hashing.
- `com.dailytrack.service.ScheduledTaskChecker` (60s fixed-rate execution in `Asia/Kolkata`).
- `com.dailytrack.service.NotificationService` and `NotificationTemplateEngine` (Gmail SMTP TLS delivery).
- `com.dailytrack.model.enums.TaskStatus` (`PENDING`, `COMPLETED`, `MISSED`, `LATE_COMPLETED`).
- Existing `activities` and `task_occurrences` MySQL schema and historical rows.
