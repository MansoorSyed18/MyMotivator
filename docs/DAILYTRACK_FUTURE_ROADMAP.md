# DailyTrack – Future Phase Strategic Roadmap (Phases 4 – 8)

This document outlines the strategic implementation roadmap for subsequent major phases of DailyTrack. 

> [!IMPORTANT]
> **Implementation Scope Notice:** The phases documented below are scheduled for future development cycles. They must not be implemented in the current milestone.

---

## Roadmap Overview & Dependency Matrix

```mermaid
flowchart TD
    Current["Current State<br/>(Core App, Streak Heatmap, Mood, Intelligence, Bulk, Clock, Alarms)"]
    Phase4["Phase 4<br/>Multi-Horizon Planning & Reflections"]
    Phase5["Phase 5<br/>AI Productivity Assistant (LLM Summaries)"]
    Phase6["Phase 6<br/>Native Android App & Background Alarms"]
    Phase7["Phase 7<br/>Face Recognition Alarm Dismissal"]
    Phase8["Phase 8<br/>Advanced Predictive Analytics & Forecasting"]

    Current --> Phase4
    Phase4 --> Phase5
    Phase4 --> Phase6
    Phase6 --> Phase7
    Phase5 --> Phase8
    Phase7 --> Phase8
```

---

## Phase 4: Multi-Horizon Planning & Reflections

### 1. Objective
Enable users to establish hierarchical goal structures across daily, weekly, and monthly horizons, combined with structured journaling reflections to close the loop between planning and execution.

### 2. Main Features
- **Hierarchical Goal Matrix:**
  - Annual/Monthly aspirational goals mapped to measurable weekly targets.
  - Habit milestones and target counter progress (e.g. "Read 12 books", "Run 150 km").
- **Weekly Planning Wizard:**
  - Guided Sunday/Monday routine to allocate target hours, select high-priority focus areas, and set weekly intent.
- **Structured Period Reflections:**
  - Weekly and Monthly reflection prompts ("What went well?", "Where were the bottlenecks?", "Adjustments for next cycle").
  - Sentiment & key learnings tagging.
- **Goal Progress Tracking:**
  - Real-time progress bars linking daily completed task occurrences to their parent goals.

### 3. Required Technical Changes
- **Backend (Spring Boot):**
  - Entities: `Goal` (`DAILY`, `WEEKLY`, `MONTHLY`, `YEARLY`), `GoalTarget`, `PeriodReflection`.
  - Repositories & Services: `GoalService`, `ReflectionService`.
  - Controllers: `/api/goals`, `/api/reflections`.
- **Frontend (React 18):**
  - New route & page: `Goals.jsx` with Kanban/milestone progress boards.
  - Reflection Journal drawer integrated into `Analytics.jsx`.
- **Database (MySQL):**
  - New tables: `goals`, `goal_milestones`, `period_reflections`.
- **External Services & Costs:**
  - $0.00 / Zero external services. Pure relational persistence.
- **Dependencies:**
  - Builds directly on Phase 0–3 core task occurrence engine.

---

## Phase 5: AI Personal Productivity Assistant

### 1. Objective
Provide personalized natural-language productivity narratives, automated behavioral diagnostics, and an interactive productivity chatbot that guides habit formation.

### 2. Main Features
- **Automated Weekly Executive Narrative:**
  - Synthesizes task completion rates, peak time windows, and mood/energy correlations into conversational prose (e.g., "This week you achieved your highest consistency on Tuesday mornings...").
- **Conversational Productivity Chatbot:**
  - "Ask DailyTrack": Users query their habit data (e.g., "Why did my focus drop on Thursday?", "What is my best time for coding?").
- **Context-Aware Recommendations:**
  - Generates personalized scheduling adjustments based on detected fatigue patterns.

### 3. Required Technical Changes
- **Backend (Spring Boot):**
  - Prompt orchestrator and prompt engineering service (`AiAssistantService.java`).
  - Integration with Gemini API / OpenAI API client with streaming response support (`Server-Sent Events`).
  - Context assembler extracting user streaks, task history, and reflections for few-shot prompt injection.
- **Frontend (React 18):**
  - Floating AI Assistant widget with streaming chat interface.
  - "Generate Narrative Summary" button on Analytics page.
- **External Services & Costs:**
  - Google Gemini API (Free tier / Pay-as-you-go per token). Estimated cost: < $0.05/user/month.
- **Dependencies:**
  - Dependent on Phase 3 (Productivity Intelligence) and Phase 4 (Reflections).

---

## Phase 6: Mobile Application & Native Background Alarms

### 1. Objective
Overcome browser-based background suspension limitations by introducing a native Android application with guaranteed lock-screen alarms, persistent background daemons, and OS-level widgets.

### 2. Main Features
- **Guaranteed Background Alarm Execution:**
  - Utilizes Android `AlarmManager.setExactAndAllowWhileIdle()` to wake the CPU and ring alarms even when device is in deep Doze mode or application is terminated.
- **Full-Screen Lockscreen Intent:**
  - Wakes up screen with full-screen activity displaying task title, category, Stop, and Snooze actions.
- **System Tray Notification Engine:**
  - Rich interactive notifications with quick actions ("Mark Complete", "Snooze 10m").
- **Home Screen App Widget:**
  - Glanceable 4x2 widget displaying today's remaining tasks and active streak counter.
- **Local Biometric Storage Vault:**
  - Prepares hardware-backed Android Keystore for biometric facial descriptors.

### 3. Required Technical Changes
- **Mobile Stack:**
  - Android native (Kotlin / Jetpack Compose) or React Native / Capacitor with custom Java native bridge.
  - Native services: `AlarmReceiver.kt`, `AlarmForegroundService.kt`, `BootReceiver.kt` (reschedules alarms upon device restart).
- **Backend:**
  - Push Notification Service (Firebase Cloud Messaging - FCM) for remote wakeups and instant schedule updates.
- **External Services & Costs:**
  - Google Firebase Cloud Messaging (Free tier). Google Play Developer account ($25 one-time registration).
- **Dependencies:**
  - Dependent on current Milestone (Alarm preferences data model) and Phase 4.

---

## Phase 7: Face Recognition Alarm System

### 1. Objective
Introduce biometric facial recognition dismissal to ensure users are awake and attentive before an alarm can be silenced.

### 2. Main Features
- **Facial Enrollment Flow:**
  - User registers facial profile by capturing 4 facial poses through device camera.
  - Generates an encrypted 128-dimensional embedding vector stored in client enclave.
- **Mandatory Biometric Dismissal:**
  - When an activity alarm with `faceRecognitionRequired = true` rings, the audio loop cannot be stopped by tapping a button.
  - User must present their face to the camera; recognition stops alarm within 100 ms of positive match.
- **Anti-Spoofing & Liveness Challenge:**
  - Micro-action verification (blink detection / gaze tracking) prevents photo/video spoofing.
- **Graceful Emergency Override:**
  - 3-step arithmetic challenge fallback if camera is occluded or in pitch darkness.

### 3. Required Technical Changes
- **Client ML Engine:**
  - Google MediaPipe Face Mesh / ML Kit Face Detection running on-device via WebAssembly/WebGPU or Android NNAPI.
  - Vector similarity cosine metric matcher.
- **Backend:**
  - Entity update: `Activity.faceRecognitionRequired` flag.
- **External Services & Costs:**
  - $0.00 / Zero external services. 100% on-device edge ML computation.
- **Dependencies:**
  - Directly dependent on Phase 6 (Android native camera permissions) and `docs/FACE_RECOGNITION_ARCHITECTURE.md`.

---

## Phase 8: Advanced Productivity & Long-Term Predictive Analytics

### 1. Objective
Deliver multi-year longitudinal productivity analysis, predictive habit failure modeling, and advanced multi-format reporting.

### 2. Main Features
- **Longitudinal Trend Analysis:**
  - Multi-year habit retention curves and seasonal consistency analysis (e.g. comparing Q1 vs Q3 performance).
- **Predictive Burnout & Failure Warnings:**
  - ML heuristic that alerts users when consecutive high-strain tasks correlate with steep mood/energy declines.
- **Executive PDF / Excel Export Engine:**
  - Generate comprehensive productivity audits for personal tracking, coaching, or corporate wellness portfolios.
- **Public Habit Shareable Badges:**
  - Dynamic SVG / PNG badges displaying verified streaks for GitHub profiles or social sharing.

### 3. Required Technical Changes
- **Backend (Spring Boot):**
  - Long-term aggregation caching using Redis / Caffeine.
  - Apache POI for Excel export and OpenPDF / iText for PDF generation.
- **Frontend (React 18):**
  - Multi-year timeline heatmaps, customizable export modals, and sharing widgets.
- **External Services & Costs:**
  - $0.00.
- **Dependencies:**
  - Dependent on accumulating at least 3–6 months of user occurrence and mood data.
