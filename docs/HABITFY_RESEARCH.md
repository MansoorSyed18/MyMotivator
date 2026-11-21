# Habitfy Research Report & Feature Inventory

**Reference Platform:** [Habitfy](https://habitfy.in/)  
**Investigation Date:** November 14, 2026  
**Auditor:** Senior Software Architect & Product Analyst  
**Methodology:** Live browser exploration of public landing pages, interactive previews, authentication routes, legal documentation, and authenticated interactive session in the live demo sandbox (`/dashboard`, `/goals/daily`, `/habits/daily`, `/habits/weekly`, `/habits/monthly`, `/habits/yearly`, `/pdf-download`, `/profile`, `/guide`, `/support`, `/suggestions/new`).

---

## 1. Executive Summary & Platform Overview

Habitfy (`habitfy.in`) is an AI-powered personal habit tracking platform and productivity web application paired with a companion Android mobile application (distributed via the Indus Appstore). The platform is positioned as a frictionless, aesthetic alternative to manual spreadsheets (Excel / Google Sheets) and complex project management tools.

### Core Value Proposition & Commercial Model
- **Pricing Structure:** Strict **one-time payment of ₹99** (discounted from ₹3,000–₹3,999) providing lifetime access across both the web dashboard and mobile app with no recurring monthly or annual subscription fees.
- **Refund Policy:** 7-day refund window (`support@habitfy.in`) with 5–10 business days processing time for duplicate charges, technical non-delivery, or accessibility issues.
- **Sync & Platform Architecture:** Cloud-synchronized single account across web and mobile.
- **Security & Privacy:** BCrypt password encryption, CSRF protection, rate-limited login endpoints, single-user data isolation.
- **Authentication Options:** Email + Password (min 8 characters with uppercase and numbers), Google OAuth ("Continue with Google"), and an instant view-only public demo mode (`/login?demo=1`).

---

## 2. Verified Feature Inventory & Classification

Each investigated feature is classified according to empirical evidence gathered directly from the live site:
- **Confirmed**: Observed live, functional, and fully documented in the application.
- **Partially Available**: Present in UI or marketed, but with restrictions or limited depth.
- **Not Available**: Explicitly absent from the application and landing pages.
- **Unable to Verify**: Private backend-only mechanics that cannot be directly inspected without internal source access.

| Feature Category | Specific Capability | Status on Habitfy | Observations & Implementation Details |
|---|---|---|---|
| **A. Habit Management** | Multi-Horizon Habit Horizons | **Confirmed** | Distinct tabs for Daily Habits, Weekly Habits, Monthly Habits, and Yearly Overview. |
| | Account Quota / Limits | **Confirmed** | Strict cap of **60 total habits** per account (20 Daily, 20 Weekly, 20 Yearly). Meter visible in `/profile`. |
| | Habit Creation & Attributes | **Confirmed** | Title, Type (Daily/Weekly/Yearly), Category tag, automatic sequence color assignment. |
| | Monthly Habit Calendar Matrix | **Confirmed** | Full-month grid (Days 1–31) with interactive checkbox checkmarks per habit. |
| | Pre-seeded Starter Habits | **Confirmed** | Automatically seeds 8 starter habits (Water, Steps, Reading, Journaling, Sleep, etc.) for new users. |
| | Multi-Year Historical Navigation | **Confirmed** | Dropdown selectors navigate history spanning from **2024 to 2030** (and 2020–2035 in year selectors). |
| | Habit Frequency / Flexible Days | **Partially Available** | Checkboxes exist for all days; users simply check the days they choose. No strict recurrence rule engine (e.g., "every Tuesday"). |
| **B. Period Management** | 24-Hour Day Goals (`/goals/daily`) | **Confirmed** | Separate daily task list that automatically rolls over and resets at midnight; previous days archived. |
| | Weekly Habits (`/habits/weekly`) | **Confirmed** | Monthly view broken into 5 weekly bands (Week 1–5) with weekly checkboxes and donut charts. |
| | Monthly Habits (`/habits/monthly`) | **Confirmed** | Single checkmark per month across all 12 months for monthly commitments. |
| | Yearly Goals (`/habits/yearly`) | **Confirmed** | 12-month tracking matrix per goal with target counters (e.g. 8/12, 67%) and notes. |
| | Periodic Reflections | **Confirmed** | Reflection textareas for each week (W1–W5 on `/habits/weekly`) and an annual review box on `/habits/yearly`. |
| **C. Dashboard & Analytics** | Executive Metric Cards | **Confirmed** | Total Habits, Habits Done Today, Monthly Completion Rate (%), Current Day Streak with fire (🔥) indicator. |
| | Calendar Streak Heatmap | **Confirmed** | Visual 35-day Git-commit style contribution heatmap showing habit density from low to high. |
| | Daily Completion Wave | **Confirmed** | Continuous line/area chart showing daily completion percentages across the active month. |
| | Granular Habit Breakdown | **Confirmed** | Completion count and percentage per habit (e.g., *Drink 2.5L Water: 10/30, 33%*). |
| | Weekly Progress Donuts | **Confirmed** | Circular donut progress charts for Week 1 through Week 5. |
| | Monthly Trend Curves | **Confirmed** | 12-month comparative trend curve across the calendar year. |
| **D. Mood & Energy** | Daily Mood Rating (1–10) | **Confirmed** | Rating buttons 1–10 (😊) embedded directly in Daily Habits table and dashboard check-in. |
| | Daily Energy Rating (1–10) | **Confirmed** | Rating buttons 1–10 (⚡) embedded directly in Daily Habits table and dashboard check-in. |
| | Mood & Energy Map | **Confirmed** | Visual monthly calendar grid color-coded across 5 score intensity tiers (1–3, 4–5, 6–7, 8–9, 10). |
| | Mood & Energy Averages | **Confirmed** | Calculated monthly averages (e.g., *Avg Mood: 7.6/10, Avg Energy: 7.2/10*). |
| | Correlation Analytics | **Partially Available** | Mood and habits are rendered in adjacent table rows for visual comparison, but no automated statistical correlation coefficient ($r$) is computed. |
| **E. Notes & Journaling** | Daily Check-in Notes | **Confirmed** | Daily notes textarea integrated into daily habit view. |
| | Weekly Reflection Notes | **Confirmed** | Dedicated textboxes for Week 1, Week 2, Week 3, Week 4, Week 5. |
| | Yearly & Goal-Specific Notes | **Confirmed** | Individual notes textbox per yearly goal plus annual reflection journal block. |
| **F. PDF Export** | Printable Habit Trackers | **Confirmed** | High-resolution A4 landscape printable sheet generator (`/pdf-download`). |
| | Multiple Design Themes | **Confirmed** | 3 themes: *Color* (violet header, color per habit), *Classic* (clean monochrome), *Pastel* (soft aesthetic). |
| | Account vs Custom Generation | **Confirmed** | Download existing account habits or enter custom habit titles on the fly. |
| **G. Notifications** | Automated SMTP / Email Alerts | **Not Available** | No email notification engine, SMTP credentials, or background email delivery exists. |
| | Task Overdue Detection | **Not Available** | Habits have no fixed start/end deadlines; no automated overdue detection engine. |
| | Mobile Push Check-ins | **Partially Available** | Promoted on mobile app landing page for daily check-in reminders. |
| **H. Account & UX** | Light / Dark Mode Toggle | **Confirmed** | Sidebar toggle instantly switches between dark and light themes. |
| | Support & Ticket System | **Confirmed** | Integrated in-app support ticket center (`/support`) and suggestion form (`/suggestions/new`). |
| | Onboarding Guide | **Confirmed** | 4-step Quick Start Guide (`/guide`) explaining creation, modification, and check-in habits. |
| | Community / Social Feeds | **Not Available** | No social feeds, friend challenges, or public sharing features. |
| | Third-party Integrations | **Not Available** | No integrations with Apple Health, Google Fit, Strava, or wearable devices. |

---

## 3. Deep-Dive: Feature-by-Feature Functionality Explanation

### 3.1. Habit Architecture & Time Horizons
Unlike simple daily to-do lists, Habitfy organizes consistency into four distinct temporal views:
1. **Daily Habits (`/habits/daily`)**:
   - Month-by-month tracking spreadsheet.
   - Rows represent habits; columns represent calendar days (1 to 28/29/30/31).
   - Each cell is a toggleable checkmark that instantly persists to the database.
   - Displays summary metrics at top: Habits Tracked (e.g. 8), Completed (e.g. 66), Possible (e.g. 104), Overall Rate (e.g. 63%).
2. **Weekly Habits (`/habits/weekly`)**:
   - Structured for habits executed once or twice a week (e.g., *Meal Prep, Deep Cleaning, Finance Review*).
   - Month broken down into Week 1 through Week 5.
   - Shows circular donut charts displaying weekly percentage completion.
3. **Monthly Habits (`/habits/monthly`)**:
   - For habits performed once a month (e.g., *Review insurance, Car maintenance, Doctor visit*).
   - Provides a 12-month calendar checklist.
4. **Yearly Goals (`/habits/yearly`)**:
   - Designed for long-term targets (e.g., *Read 24 books this year, Run 500 km, Save ₹1,00,000*).
   - Includes target counters (e.g. target 12, completed 8, progress 67%).
   - Rows have 12 monthly completion checkmarks and reflection textboxes.

### 3.2. Dedicated "24-Hour Day Goals" (`/goals/daily`)
- **Key Distinction**: Habits are long-term recurring behaviors, while Day Goals are one-off daily objectives (e.g., "Submit tax documents today", "Call the plumber").
- **Automatic Midnight Rollover**: At 00:00, the daily goal list resets automatically. Yesterday's goals are archived into historical day logs, giving the user a fresh slate every morning without losing historical accountability.

### 3.3. Mood & Energy Tracking System
- Integrated seamlessly into the habit tracking workflow rather than residing in a disconnected journal.
- Two 10-point scale widgets:
  - **Mood**: 1 (Terrible) to 10 (Euphoric) with 😊 icon.
  - **Energy**: 1 (Exhausted) to 10 (Peak vitality) with ⚡ icon.
- **Mood & Energy Map**: A color-coded calendar grid showing monthly mood fluctuations across 5 intensity bands. Helps users visually identify whether low habit completion coincides with dips in energy or mood.

### 3.4. Printable PDF Sheet Generation (`/pdf-download`)
- Bridges the gap between digital and analog bullet-journal tracking.
- Generates pixel-perfect A4 Landscape (297 × 210 mm) printable PDF templates.
- **Themes**:
  - *Color*: Vibrant violet branding with colored category pills.
  - *Classic*: High-contrast black-and-white for crisp, ink-efficient home printing.
  - *Pastel*: Aesthetic soft mint, blush pink, and lavender styling.

### 3.5. Gamification & Streaks
- **Day Streak Metric**: Displays consecutive days where at least one habit was completed, highlighted with a fire (🔥) emoji.
- **Git-style Activity Heatmap**: 35-day grid displaying habit completion intensity through progressive color shading (empty -> light -> medium -> dark -> vibrant).

---

## 4. Notable Differences: Habitfy vs DailyTrack

| Dimension | Habitfy (`habitfy.in`) | DailyTrack (Current Project) |
|---|---|---|
| **Core Paradigm** | Habit Checklist & Streak Tracker | Schedule & Task-Occurrence Execution Engine |
| **Time Awareness** | Date-based only (Did you do it on March 15?) | Time-window based (`startTime` to `endTime` in `Asia/Kolkata`) |
| **Task Lifecycle** | Binary toggle (Checked / Unchecked) | Full lifecycle (`PENDING` -> `COMPLETED`, `MISSED`, `LATE_COMPLETED`) |
| **Background Automation**| None on web (Manual check-ins only) | Automatic background scheduler (`ScheduledTaskChecker` every 60s) |
| **Notifications** | Mobile push check-in reminders | Automated dynamic Gmail SMTP multipart emails with task details & CTAs |
| **Schedule Types** | Generic Daily, Weekly, Yearly categories | `FIXED_WEEKLY`, `CUSTOMIZABLE`, `TEMPORARY` (Date-range overrides) |
| **Mood & Energy** | Embedded 1–10 rating & visual heatmap | Missing |
| **Multi-Horizon Goals** | Daily, Weekly bands, Monthly, Yearly targets | Weekly analytics only; lacks explicit yearly goal targets |
| **Streaks & Heatmap** | 35-day activity heatmap & streak counter | Weekly bar chart only; lacks streak counter & calendar heatmap |
| **Paper Export** | A4 Landscape PDF generator (3 themes) | Missing |
| **Theme Support** | Dark & Light mode toggle | Dark mode only |

---

## 5. Summary Conclusion

Habitfy excels in **visual simplicity, streak motivation, mood/energy mapping, multi-horizon goal visualization, and analog printable exports**. 

However, Habitfy completely lacks DailyTrack's **robust backend scheduling, exact time-window execution, automated overdue detection, late completion states, and dynamic automated email delivery pipeline**.

By incorporating Habitfy's visual tracking, streak tracking, mood mapping, and multi-horizon structures into DailyTrack's existing schedule and occurrence architecture, DailyTrack will become a significantly more comprehensive and superior productivity platform.
