# LifeGrid - Personal Productivity, Routine & Habit Intelligence System

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-18-blue.svg)](https://react.dev/)
[![MySQL](https://img.shields.io/badge/MySQL-8.4-orange.svg)](https://www.mysql.com/)
[![Tailwind CSS](https://img.shields.io/badge/TailwindCSS-v3-38bdf8.svg)](https://tailwindcss.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

**LifeGrid** is an advanced, full-stack Personal Productivity & Routine Management Platform built with **React 18**, **Java Spring Boot 3.3.5**, and **MySQL 8.4**. It is engineered to help individuals build consistent habits, track daily schedules in real time, analyze energy and emotional vitality, receive automated Gmail alerts, and unlock personalized productivity intelligence.

---

## 🚀 Key Features

### 1. Dual-Column Routine & Execution Workspace (`/activities`)
- **Today's Actionable Agenda:** View today's schedule occurrences with status tags, scheduled time blocks, and 1-click completion toggles.
- **Overdue & Late Completion:** Overdue activities can still be marked complete, awarding a distinct `LATE_COMPLETED` badge.
- **Occurrence Reflection Notes:** Inline personal notes and progress logs attached per occurrence.
- **Upcoming 7-Day Horizon:** Grouped chronologically by date with category indicators and time slots.

### 2. Multi-Schedule Management & Safe Bulk Actions (`/schedules`)
- **Flexible Routines:** Fixed Weekly routines, customizable sessions, and temporary date-range projects.
- **Batch Selection & Bulk Delete:** Select multiple schedules with count indicators and safety confirmation dialog.
- **Zero Historical Data Loss:** Soft-delete preserves all past `COMPLETED` and `MISSED` occurrences so that heatmaps, streaks, and analytics remain 100% accurate.

### 3. Smart Activity Alarm System (Synthesized Web Audio API)
- **Zero External Assets:** Native browser oscillator synthesis providing 4 pleasant alarm tones (`gentle_chime`, `digital_beep`, `bell_chime`, `marimba`).
- **Flexible Offsets:** Configure alarms to trigger at activity start, 5, 10, 15, or 30 minutes in advance.
- **Interactive Controls:** Built-in alarm dialog with **Stop** and **Snooze (5 Min)** controls, paired with browser desktop notifications.

### 4. Continuous Analog & Digital Live Clock
- **Asia/Kolkata (`UTC+05:30`) Precision:** Live synchronized digital clock showing hours, minutes, seconds, and date.
- **60fps Smooth Sweep:** Analog clock powered by `requestAnimationFrame` and direct SVG DOM rotation, ensuring smooth movement without triggering 60fps React state re-renders.

### 5. Habitfy-Inspired Streak Engine & Activity Heatmap
- **Daily Streak Calculation:** Dynamic calculation of current streak and longest historical streak.
- **GitHub-Style Contribution Heatmap:** Visualizes daily routine completion intensity over rolling 365-day blocks.

### 6. Daily Mood & Energy Check-in (`1–10 Scale`)
- **Emotional Rhythm & Vitality:** Daily check-in recording Mood (1–10), Energy (1–10), and optional personal reflection journals.
- **Zero Duplicate Bloat:** Single record per user per calendar day with seamless updates.

### 7. Personalized Productivity Intelligence Engine (`/analytics`)
- **Time-Window Optimization:** Compares Morning, Afternoon, and Evening completion rates to pinpoint peak focus hours.
- **Mood & Energy Alignment:** Correlates how well-being impacts completion consistency.
- **Historical Monthly Stepper:** Interactive "View Past Months" selector across 2024–2026 with forward-navigation protection.

### 8. Automated Gmail SMTP Notification Pipeline (`/notifications`)
- **100% Automatic Scheduled Checker:** Background cron running every 60 seconds detecting missed or upcoming activities.
- **HTML + Plain-Text Templates:** Task details, contextual encouragement, and progress snapshots formatted dynamically.
- **Per-Schedule Recipient Routing:** Choose between Account Common Email or Custom Email destinations.
- **Audit Center & Test Dispatcher:** Full transmission audit logs with collapsible details.

---

## 🛠️ Technology Stack

| Layer | Technologies |
|---|---|
| **Frontend** | React 18, Vite, Tailwind CSS v3, Recharts, Lucide Icons, Axios, Web Audio API |
| **Backend** | Java 21 / 27, Spring Boot 3.3.5, Spring Security, Spring Data JPA, Hibernate 6, Spring Mail |
| **Database** | MySQL 8.4 (`lifegrid` schema) |
| **Security** | JWT Stateless Authentication (HMAC-SHA256), BCrypt Password Hashing |
| **Email Gateway** | Google Gmail SMTP (`smtp.gmail.com:587`, STARTTLS) |
| **Timezone** | `Asia/Kolkata` (Enforced across JPA, Jackson, background scheduler, and UI clocks) |

---

## 📁 Project Architecture

```
LifeGrid/
├── backend/
│   ├── src/main/java/com/lifegrid/
│   │   ├── config/          # Security, JWT, CORS, Exception Handling
│   │   ├── controller/      # REST API Controllers
│   │   ├── dto/             # Data Transfer Objects
│   │   ├── model/           # JPA Entities (User, Activity, TaskOccurrence, MoodEnergyLog, NotificationLog)
│   │   ├── repository/      # Spring Data JPA Repositories
│   │   ├── service/         # Business Logic, Schedulers, Analytics Engines
│   │   └── LifeGridApplication.java
│   ├── src/main/resources/  # application.properties
│   └── pom.xml              # Maven dependencies & build configuration
├── frontend/
│   ├── src/
│   │   ├── components/      # Navbar, LiveClock, StreakHeatmap, AlarmManager, MonthlyMoodAnalytics...
│   │   ├── context/         # AuthContext
│   │   ├── pages/           # Dashboard, Activities, Schedules, Analytics, Notifications, Login, Register
│   │   ├── services/        # api.js, alarmSoundService.js
│   │   ├── App.jsx
│   │   └── main.jsx
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
└── docs/                    # System audit, feature gap analysis, face recognition & future roadmap
```

---

## 🚀 Getting Started

### Prerequisites
- **Java JDK**: 21 or higher
- **Maven**: 3.9+
- **Node.js**: v20+ and **npm** 10+
- **MySQL**: 8.0+ or 8.4+ running locally on port `3306`

### 1. Database Setup
```sql
CREATE DATABASE IF NOT EXISTS lifegrid CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. Backend Configuration
Configure `backend/src/main/resources/application.properties`:
```properties
server.port=8080
spring.datasource.url=jdbc:mysql://localhost:3306/lifegrid?useSSL=false&serverTimezone=Asia/Kolkata&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=YourPassword
```

Run the backend:
```bash
cd backend
mvn spring-boot:run
```

### 3. Frontend Setup
```bash
cd frontend
npm install
npm run dev
```

Open your browser at **`http://localhost:5173`**.

---

## 🧪 Testing

Execute backend test suite:
```bash
cd backend
mvn test
```
*Current test pass rate: **37/37 passing (0 failures, 0 errors)**.*

Build frontend production bundle:
```bash
cd frontend
npm run build
```

---

## 📜 License
This project is open-source and available under the [MIT License](LICENSE).
