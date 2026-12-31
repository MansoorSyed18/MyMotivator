# MyMotivator — Personal Productivity, Routine & Habit Intelligence

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-568A6C.svg)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-19-568579.svg)](https://react.dev/)
[![Vite](https://img.shields.io/badge/Vite-8-8478A3.svg)](https://vitejs.dev/)
[![MySQL](https://img.shields.io/badge/MySQL-8.4-6D82A4.svg)](https://www.mysql.com/)
[![Tailwind CSS](https://img.shields.io/badge/TailwindCSS-v3-6F9C91.svg)](https://tailwindcss.com/)

**MyMotivator** is a full-stack personal productivity and routine management platform designed around a calm, soft pastel light theme (sage, mist blue, and muted lavender). It combines schedule execution, a monthly calendar, daily & monthly completion tracking, streaks, mood & energy check-ins, analytics, and automated email notifications.

---

## Key Features

- **Dashboard (`/`)** — Monthly calendar (Sun–Sat, leap-year aware, current-month dates only), independent **Daily** and **Monthly** completion rate cards, scheduled/completed/missed summary strip, live analog & digital `Asia/Kolkata` clock, 35-day activity heatmap, streak tracker, and daily mood/energy check-in.
- **Activities (`/activities`)** — Responsive split workspace with a dedicated left calendar day-selector (~32%) and right activity list (~68%). Supports on-time completion, late completion, missed status, upcoming future tasks (excluded from completion rates), reflection notes, and alarm indicators.
- **Schedules (`/schedules`)** — Create, edit, and soft-delete (single or bulk) fixed weekly, customizable, and temporary date-range routines while preserving all historical completion records.
- **Analytics (`/analytics`)** — Weekly completion performance (Sun–Sat), monthly productivity analysis (completion rate, distinct weighted timeliness score, consistency, best/lowest day, category breakdown), personalized insights, and separate mood & energy trends.
- **Notifications (`/notifications`)** — Privacy-friendly delivery log showing only activity title, notification type, event label, timestamp (`Asia/Kolkata`), and status (**Sent**, **Failed**, **Pending**). Recipient addresses, email bodies, and SMTP details are never exposed in the UI.
- **Settings (`/settings`)** — Configurable backend API URL, notification permissions, alarm tone preview, and runtime connectivity check.

---

## Theme Palette

| Role | Color | Hex |
|---|---|---|
| Main Background | Soft Sage Canvas | `#EAF0ED` |
| Secondary Background | Mist Blue | `#E7EEF3` |
| Card Background | Tinted Off-White | `#F3F6F3` |
| Alternate Card | Pale Sage | `#E8F0ED` |
| Primary Text | Eucalyptus Charcoal | `#293B3A` |
| Secondary Text | Muted Sage Slate | `#62736F` |
| Primary Accent | Sage Teal | `#568579` / `#6F9C91` |
| Secondary Accent | Mist Blue | `#8799B8` |
| Tertiary Accent | Muted Lavender | `#A49ABD` |
| Success | Soft Green | `#79A58B` |
| Warning | Soft Amber | `#D5AD72` |
| Error / Missed | Soft Rose | `#C98282` |
| Borders | Soft Sage Gray | `#D8E2DC` |

---

## Architecture

| Layer | Technologies |
|---|---|
| **Frontend** | React, Vite, Tailwind CSS v3, Recharts, Lucide Icons, Axios, Web Audio API |
| **Backend** | Java 21, Spring Boot 3.3.5, Spring Security, Spring Data JPA, Hibernate 6, Spring Mail |
| **Database** | MySQL 8.4 (existing schema preserved for backward compatibility) |
| **Auth** | Stateless JWT (HMAC-SHA256) + BCrypt password hashing |
| **Timezone** | `Asia/Kolkata` across API, scheduler, analytics, and UI clocks |

> **Technical note on internal identifiers:** While all user-facing branding is **MyMotivator**, internal Java package names (`com.lifegrid`), Maven artifact ID, and the existing MySQL schema name (`lifegrid`) are intentionally preserved so existing databases, migrations, and APIs continue running without breaking changes.

```text
MyMotivator/
├── backend/                  # Spring Boot 3.3.5 REST API + Dockerfile
│   ├── src/main/java/com/lifegrid/
│   └── src/main/resources/application.properties
├── frontend/                 # React + Vite frontend (Vercel-ready)
│   ├── public/favicon.svg    # MyMotivator emblem
│   ├── src/                  # Components, pages, context, services, utils
│   ├── .env.example          # VITE_API_BASE_URL template
│   └── vercel.json           # Vite build & SPA routing rewrites
├── .env.example              # Backend environment variable template
├── docker-compose.yml        # Optional container stack (no hardcoded secrets)
└── docs/                     # Deployment & future roadmap docs
```

---

## Environment Variables

### Backend (Root `.env` — never commit `.env`)
Copy `.env.example` to `.env` and fill in your local values:

| Variable | Required | Description |
|---|---|---|
| `DB_URL` | Yes | MySQL JDBC connection string |
| `DB_USERNAME` | Yes | MySQL username |
| `DB_PASSWORD` | Yes | MySQL password (no default in source) |
| `JWT_SECRET` | Yes | Random 256-bit (32+ char) signing secret |
| `CORS_ALLOWED_ORIGINS` | Recommended | Comma-separated allowed frontend origins (e.g. `https://your-app.vercel.app`) |
| `MAIL_HOST` / `MAIL_PORT` | Optional | SMTP host/port (defaults to `smtp.gmail.com` / `587`) |
| `MAIL_USERNAME` / `MAIL_PASSWORD` | Optional | Gmail SMTP credentials / App Password |

### Frontend (`frontend/.env.example` / Vercel Settings)
| Variable | Description |
|---|---|
| `VITE_API_BASE_URL` | Public HTTPS URL of your Spring Boot backend ending in `/api` (e.g. `https://your-backend.example.com/api`). Leave empty locally to use Vite's `/api` proxy. |

> **Security:** Never place database passwords, JWT secrets, SMTP passwords, or private API keys in any `VITE_*` variable. All `VITE_*` variables are bundled into browser JavaScript.

---

## Local Development

### Prerequisites
- Java JDK 21+ and Maven 3.9+
- Node.js 20+ and npm 10+
- MySQL 8.0+ / 8.4+

### 1. Start the Backend
```powershell
Copy-Item .env.example .env
# Edit .env with your local DB_PASSWORD and a strong 32+ char JWT_SECRET

Get-Content .env | ForEach-Object {
    if ($_ -match '^([^#=]+)=(.*)$') {
        [System.Environment]::SetEnvironmentVariable($matches[1].Trim(), $matches[2].Trim(), "Process")
    }
}
cd backend
mvn spring-boot:run
```

### 2. Start the Frontend
```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`.

---

## Build & Testing

```bash
# Backend unit tests
cd backend && mvn test

# Frontend production build
cd frontend && npm run build
```

---

## Deployment Architecture (Vercel Frontend + Separate Backend)

Vercel hosts the **React + Vite static frontend**. The **Spring Boot backend** and **MySQL database** must be hosted separately (e.g. Render, Railway, Fly.io, or a VPS with Docker).

### Deploying the Frontend to Vercel
1. Push your repository to GitHub (see below).
2. Sign in to [vercel.com](https://vercel.com) → **Add New Project** → import your repository.
3. Configure:
   - **Root Directory:** `frontend`
   - **Framework Preset:** `Vite`
   - **Build Command:** `npm run build`
   - **Output Directory:** `dist`
4. Add Environment Variable:
   - `VITE_API_BASE_URL` = `https://<your-hosted-backend-domain>/api`
5. Click **Deploy**. `frontend/vercel.json` handles SPA route rewrites so refreshing `/activities`, `/analytics`, `/schedules`, etc. works cleanly.
6. On your **hosted Spring Boot backend**, set:
   - `CORS_ALLOWED_ORIGINS` = `https://<your-project>.vercel.app`
   - `APP_FRONTEND_URL` = `https://<your-project>.vercel.app`

---

## Optional: Renaming the GitHub Repository to `MyMotivator`
1. Open your repository on GitHub → **Settings** → **General** → **Repository name**.
2. Rename it to `MyMotivator` and confirm.
3. Update your local Git remote:
   ```bash
   git remote set-url origin https://github.com/<your-username>/MyMotivator.git
   ```
   *(Do not rename or push automatically without verifying `git status`.)*
