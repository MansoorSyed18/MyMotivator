# DailyTrack Technical Implementation Roadmap

**Project:** DailyTrack - Personal Productivity & Schedule Tracking System  
**Document Version:** 1.0 (Post-Habitfy Research & Gap Analysis)  
**Date:** November 14, 2026  
**Status:** Architecture Proposal (Awaiting User Approval Before Code Implementation)

---

## 1. Guiding Principles & Zero-Regression Commitments

1. **Non-Destructive Evolution:** All new capabilities must be introduced as additive entities, non-null default columns, or complementary UI views. No existing tables, columns, or rows will be dropped or modified destructively.
2. **Preserve the Core Execution Engine:** DailyTrack's time-window scheduling (`startTime` to `endTime`), automatic 60-second overdue detection in `Asia/Kolkata`, `LATE_COMPLETED` workflow, and dynamic Gmail SMTP email notifications are its core competitive advantages. They must remain 100% operational.
3. **No Redundant Subsystems:** We will not create separate "habit" tables that duplicate the existing `activities` and `task_occurrences` pipeline. Instead, habits are represented within `activities`, while separate lightweight entities are introduced only for genuinely distinct concepts (e.g. 24h day goals, mood logs, multi-horizon reflections).
4. **Phased Rollout:** Changes are divided into independent, verifiable phases so that each phase can be tested in isolation before moving to the next.

---

## 2. Phased Implementation Roadmap

```mermaid
flowchart TD
    P0["Phase 0: Database Extensions & Safety Baseline"] --> P1["Phase 1: Streak Engine & Activity Heatmap"]
    P1 --> P2["Phase 2: Mood & Energy Tracking System"]
    P2 --> P3["Phase 3: 24-Hour Day Goals (Lightweight Scratchpad)"]
    P3 --> P4["Phase 4: Multi-Horizon Planning & Reflections (Weekly/Yearly)"]
    P4 --> P5["Phase 5: Printable PDF Habit Tracker Generator"]
    P5 --> P6["Phase 6: UI/UX Modernization & Theme Toggle (Light/Dark)"]
```

---

### Phase 0: Database Extensions & Safety Baseline
- **Objective:** Create the required database tables and baseline indexes using Hibernate `ddl-auto=update` without altering existing data.
- **Tasks:**
  1. Add new JPA entities: `MoodEnergyLog`, `DailyGoal`, `UserStreak`, `YearlyGoal`, `PeriodReflection`.
  2. Add foreign keys referencing `users(id)` with `ON DELETE CASCADE`.
  3. Ensure all existing tables (`users`, `activities`, `task_occurrences`, `notification_logs`) remain untouched.

---

### Phase 1: Streak Engine & Activity Heatmap
- **Objective:** Motivate users through consecutive day tracking and Git-style contribution visualization.
- **Backend Enhancements:**
  - Create `StreakService` to compute:
    - `currentStreak`: Consecutive days ending today (or yesterday if today's tasks are pending) where $\ge 1$ activity was marked `COMPLETED` or `LATE_COMPLETED`.
    - `longestStreak`: All-time maximum consecutive days.
    - `dailyActivityDensity`: Map of dates to completion counts for the last 35 days (and 365 days for yearly view).
  - Add API endpoint: `GET /api/analytics/streaks`.
- **Frontend Enhancements:**
  - Add **Day Streak Card** (with 🔥 indicator) to the top of `Dashboard.jsx`.
  - Add **35-Day Activity Heatmap** component to `Dashboard.jsx` featuring 5 color-density levels:
    - Level 0: 0 completions (slate-800)
    - Level 1: 1–2 completions (sky-900)
    - Level 2: 3–4 completions (sky-700)
    - Level 3: 5–6 completions (sky-500)
    - Level 4: 7+ completions (sky-400 / emerald-400)
  - Tooltips displaying: `"Date: X | Completed: Y tasks | Status: Active Streak"`.

---

### Phase 2: Mood & Energy Tracking System
- **Objective:** Allow users to log daily emotional and energy levels and visualize correlations with habit adherence.
- **Backend Enhancements:**
  - Entity: `MoodEnergyLog` (Fields: `id`, `user_id`, `log_date`, `mood_score` [1-10], `energy_score` [1-10], `notes`).
  - Repository: `MoodEnergyLogRepository` with `findByUserAndLogDate`.
  - API Endpoints:
    - `POST /api/mood`: Record or update today's mood & energy score.
    - `GET /api/mood/monthly?year=YYYY&month=MM`: Retrieve monthly mood & energy map data, averages, and completion correlation.
- **Frontend Enhancements:**
  - Add **"How are you feeling today?" Widget** on `Dashboard.jsx`:
    - 1-click rating buttons (1 to 10) for Mood (😊) and Energy (⚡).
  - Add **Mood & Energy Map Component** on `Analytics.jsx`:
    - Month calendar grid with color intensity representing mood/energy tiers.
    - Summary badges: `Avg Mood: 7.8/10`, `Avg Energy: 7.4/10`.
    - Correlation insight card comparing high-energy vs low-energy habit completion percentages.

---

### Phase 3: 24-Hour Day Goals (Lightweight Scratchpad)
- **Objective:** Provide a fast, zero-friction to-do checklist for one-off tasks that do not belong in recurring schedules.
- **Backend Enhancements:**
  - Entity: `DailyGoal` (Fields: `id`, `user_id`, `goal_date`, `title`, `completed`, `completed_at`, `priority`).
  - Repository: `DailyGoalRepository` with `findByUserAndGoalDateOrderByCreatedAtAsc`.
  - Auto-Rollover Logic:
    - In `ScheduledTaskChecker` (midnight cycle in `Asia/Kolkata`): Yesterday's completed goals are archived. Unfinished goals can optionally be rolled over to today upon user preference.
  - API Endpoints:
    - `GET /api/goals/daily?date=YYYY-MM-DD`: Get day goals for date.
    - `POST /api/goals/daily`: Create new day goal.
    - `PATCH /api/goals/daily/{id}/toggle`: Toggle completion status.
    - `DELETE /api/goals/daily/{id}`: Delete goal.
- **Frontend Enhancements:**
  - Add **"Today's 24h Goals" Card** to `Dashboard.jsx` alongside the Scheduled Activities checklist.
  - Quick inline input field: `[ + Add goal for today... ] [ Add ]`.
  - Strikethrough visual toggle when completed.

---

### Phase 4: Multi-Horizon Planning & Reflections
- **Objective:** Extend DailyTrack's tracking horizons to include 5-week monthly views, yearly goals, and structured periodic reflections.
- **Backend Enhancements:**
  - Entity: `YearlyGoal` (Fields: `id`, `user_id`, `year`, `title`, `category`, `target_count`, `monthly_completions` [JSON or bitmask for Jan-Dec], `notes`).
  - Entity: `PeriodReflection` (Fields: `id`, `user_id`, `period_type` [WEEKLY, YEARLY], `period_identifier` [e.g. `2026-W45`, `2026`], `content`).
  - API Endpoints:
    - `GET /api/goals/yearly?year=YYYY` & `POST /api/goals/yearly` & `PATCH /api/goals/yearly/{id}/month/{month}`.
    - `GET /api/reflections?period=...` & `POST /api/reflections`.
- **Frontend Enhancements:**
  - Add **Yearly Goals Tab** in `Schedules.jsx` or a dedicated view:
    - Annual goals table with 12 monthly checkboxes (Jan–Dec), target progress meter (e.g. 8/12, 67%), and notes textarea.
    - Yearly reflection editor: "Annual review & takeaways for 2026".
  - In `Analytics.jsx`:
    - Add 5-week monthly breakdown cards with circular donut progress indicators.
    - Add weekly reflection textboxes (Week 1 through Week 5).

---

### Phase 5: Printable PDF Habit Tracker Generator
- **Objective:** Allow users to export aesthetic, high-resolution A4 landscape printable habit sheets for physical journaling.
- **Implementation Strategy:**
  - Client-side PDF generation using `jspdf` + `jspdf-autotable` (or lightweight backend generation with OpenPDF/iText). Client-side generation has zero server load and instant rendering.
- **Features:**
  - Paper format: **A4 Landscape** ($297 \times 210\text{ mm}$).
  - Two modes:
    1. *Download Existing Habits*: Pulls active user routines from `/api/activities` and formats them into rows.
    2. *Custom Printable Sheet*: Allows user to type custom habit titles on the fly.
  - **3 Visual Themes**:
    - **Color**: Vibrant header gradient with colored category pills.
    - **Classic**: Minimalist monochrome black/white for clean ink-jet printing.
    - **Pastel**: Aesthetic lavender, blush, and mint design.
- **Frontend Integration:**
  - Add "Printable PDF" button in Navbar or Routines header, opening an export modal with live preview and theme selector.

---

### Phase 6: UI/UX Modernization & Theme Switching
- **Objective:** Modernize the interface with light/dark theme support and zero-friction onboarding templates.
- **Tasks:**
  - Configure Tailwind CSS `darkMode: 'class'`.
  - Add a Theme Toggle button (Sun / Moon icon) in `Navbar.jsx`.
  - Persist theme selection in `localStorage('dailytrack_theme')`.
  - Ensure all dark-slate cards have corresponding light-mode counterparts (`bg-white border-slate-200 text-slate-800`).
  - Add **Starter Habit Templates Modal** on empty schedules page offering pre-configured habits (e.g., *Drink 2.5L Water, Read 20 Pages, Morning Exercise, Plan Top 3*).

---

## 3. Proposed Database Schema Changes (Non-Destructive DDL)

The following tables are additive and do not alter existing tables:

```sql
-- 1. Daily Goals (Lightweight 24-hour scratchpad)
CREATE TABLE IF NOT EXISTS daily_goals (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    goal_date DATE NOT NULL,
    title VARCHAR(200) NOT NULL,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    completed_at DATETIME NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_daily_goals_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_goal_date (user_id, goal_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Mood & Energy Logs
CREATE TABLE IF NOT EXISTS mood_energy_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    log_date DATE NOT NULL,
    mood_score INT NOT NULL, -- 1 to 10
    energy_score INT NOT NULL, -- 1 to 10
    reflection_notes VARCHAR(1000) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_mood_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_log_date (user_id, log_date),
    INDEX idx_mood_date (user_id, log_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. User Streaks Summary Cache
CREATE TABLE IF NOT EXISTS user_streaks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    current_streak INT NOT NULL DEFAULT 0,
    longest_streak INT NOT NULL DEFAULT 0,
    last_completed_date DATE NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_streak_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_streak (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Yearly Goals (Long-term annual milestones)
CREATE TABLE IF NOT EXISTS yearly_goals (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    goal_year INT NOT NULL,
    title VARCHAR(200) NOT NULL,
    category VARCHAR(50) NOT NULL DEFAULT 'Personal',
    target_count INT NOT NULL DEFAULT 12,
    monthly_completions VARCHAR(50) NOT NULL DEFAULT '0,0,0,0,0,0,0,0,0,0,0,0', -- 12 months flags
    notes VARCHAR(1000) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_yearly_goals_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_year (user_id, goal_year)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Period Reflections (Weekly and annual journal reflections)
CREATE TABLE IF NOT EXISTS period_reflections (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    period_type VARCHAR(20) NOT NULL, -- 'WEEKLY' or 'YEARLY'
    period_key VARCHAR(30) NOT NULL, -- e.g. '2026-W45', '2026'
    reflection_text TEXT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_reflections_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_period (user_id, period_type, period_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

## 4. Proposed Backend REST APIs

| Module | Method | Endpoint | Description | Request / Query |
|---|---|---|---|---|
| **Streaks** | `GET` | `/api/streaks` | Current streak, longest streak, and 35-day activity density map | Auth token |
| **Mood** | `POST` | `/api/mood` | Log or update today's mood (1-10) and energy (1-10) | `{ moodScore, energyScore, notes }` |
| | `GET` | `/api/mood/monthly` | Get monthly mood & energy map data and averages | `?year=2026&month=11` |
| **Day Goals** | `GET` | `/api/goals/daily` | Get list of day goals for date | `?date=2026-11-14` |
| | `POST` | `/api/goals/daily` | Add a new 24h day goal | `{ title, priority }` |
| | `PATCH` | `/api/goals/daily/{id}/toggle` | Toggle goal completion status | None |
| | `DELETE` | `/api/goals/daily/{id}` | Delete a day goal | None |
| **Yearly Goals**| `GET` | `/api/goals/yearly` | Get yearly goals for a year | `?year=2026` |
| | `POST` | `/api/goals/yearly` | Create a yearly goal | `{ title, category, targetCount }` |
| | `PATCH` | `/api/goals/yearly/{id}/month/{month}` | Toggle completion for a specific month (1-12) | None |
| **Reflections** | `GET` | `/api/reflections` | Retrieve reflection note | `?type=WEEKLY&key=2026-W45` |
| | `PUT` | `/api/reflections` | Save or update reflection note | `{ type, key, text }` |

---

## 5. Notification Compatibility Strategy

A core requirement is ensuring new Habitfy-inspired features do **not** flood users with unwanted emails or disturb the working Gmail SMTP pipeline:
1. **Daily Goals (Scratchpad)**:
   - Day goals are lightweight to-dos and **do NOT trigger automated email notifications**.
   - Email notifications remain strictly bound to scheduled `activities` (where users explicitly enable `emailAlert = true`).
2. **Mood & Energy Logging**:
   - Purely analytical; zero notification dispatches.
3. **Yearly Goals & Reflections**:
   - Zero notification dispatches.
4. **Existing Routines & Activities**:
   - Continue using `NotificationService` and `NotificationTemplateEngine` for `TASK_MISSED`, `UPCOMING_REMINDER`, `TASK_COMPLETED`, and `LATE_COMPLETED` exactly as designed.

---

## 6. Testing & Validation Strategy

Before any production deployment of subsequent phases:
1. **Automated Unit Testing**:
   - `StreakServiceTest`: Validate streak calculations across edge cases (skipping days, leap years, late completions, timezone transitions).
   - `MoodEnergyServiceTest`: Validate score constraints (1 to 10 range check) and month-over-month averages.
   - `DailyGoalServiceTest`: Validate midnight rollover behavior.
2. **Regression Testing**:
   - Verify that all existing unit tests in `NotificationTemplateEngineTest` continue passing 10/10.
   - Run `verify_email_system.ps1` to prove zero regressions in Gmail SMTP dispatching, schedule recipient routing (`COMMON` vs `CUSTOM`), and 60-second scheduler heartbeats.
3. **Frontend Production Build**:
   - Execute `npm run build` to verify clean bundle generation without JSX, CSS, or TypeScript errors.

---

## 7. Recommended Implementation Order

To maintain stability and deliver immediate user value, the recommended implementation sequence is:

| Step | Milestone | User Value Delivered | Technical Risk |
|---|---|---|---|
| **Step 1** | **Phase 1: Streak Engine & Activity Heatmap** | Immediate gamification and visual reward for completing existing routines. | **Minimal** (Read-only aggregation over existing occurrences) |
| **Step 2** | **Phase 2: Mood & Energy Tracking** | 1-click emotional check-in and monthly energy calendar. | **Very Low** (Single new table, isolated component) |
| **Step 3** | **Phase 3: 24-Hour Day Goals** | Unlocks ad-hoc to-dos on Dashboard without creating formal routines. | **Low** (Isolated entity, simple CRUD) |
| **Step 4** | **Phase 5: Printable PDF Habit Tracker** | High-aesthetic analog export with 3 visual themes. | **Zero** (Client-side utility, no database impact) |
| **Step 5** | **Phase 4: Multi-Horizon Planning & Reflections** | Yearly goals and weekly reflection journals for long-term consistency. | **Low** (Separate tab and entity) |
| **Step 6** | **Phase 6: Light/Dark Theme Switching** | Clean visual polish and paper-like aesthetic options. | **Low** (Tailwind CSS configuration) |

---

## 8. Conclusion

DailyTrack is already architecturally superior to Habitfy in automated background scheduling, time-window execution, and intelligent email notifications.

By executing this phased roadmap, DailyTrack will incorporate Habitfy's visual appeal, streak motivation, mood awareness, and multi-horizon goal planning without disturbing any existing functionality.

**Development will begin only after user review and explicit approval.**
