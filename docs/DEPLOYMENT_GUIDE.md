# LifeGrid – Production Deployment Guide

This document outlines the step-by-step process for deploying LifeGrid (Spring Boot 3.3.5 + React 18 + MySQL 8.4) to the cloud using **Render**, **Railway**, or **Docker Compose**.

---

## Architecture Overview

```mermaid
flowchart LR
    Client["User Browser"] -->|HTTPS| Frontend["React 18 + Vite (Static / Nginx)"]
    Client -->|HTTPS /api| Backend["Spring Boot 3.3.5 (Java 21 Docker)"]
    Backend -->|TCP 3306| Database["MySQL 8.4 (Managed DB)"]
```

---

## Option 1: 1-Click Deployment via Render (Recommended)

Render provides free hosting for web services, static sites, and Docker containers directly integrated with GitHub.

### Step 1: Provision a Free Cloud MySQL Database
Choose any free cloud MySQL provider:
- **Aiven.io** (Free forever MySQL 8.0/8.4): [https://aiven.io](https://aiven.io)
- **Railway.app** (Free tier MySQL): [https://railway.app](https://railway.app)
- **Clever Cloud** (Free MySQL addon): [https://clever-cloud.com](https://clever-cloud.com)

Obtain the connection URL, username, and password:
- `DB_URL`: `jdbc:mysql://<host>:<port>/<database>?createDatabaseIfNotExist=true&useSSL=true&serverTimezone=Asia/Kolkata`
- `DB_USERNAME`: `<username>`
- `DB_PASSWORD`: `<password>`

### Step 2: Deploy Using the Render Blueprint
1. Log in to [Render.com](https://render.com) using your GitHub account.
2. Click **New +** in the top right and select **Blueprint**.
3. Connect your repository: `MansoorSyed18/LifeGrid`.
4. Render automatically detects `render.yaml` and sets up:
   - **`lifegrid-backend`** (Docker Web Service running Spring Boot).
   - **`lifegrid-frontend`** (Static Site serving React with SPA rewrites).
5. When prompted for environment variables, enter:
   - `DB_URL`: Your cloud MySQL JDBC URL.
   - `DB_USERNAME`: Your MySQL username.
   - `DB_PASSWORD`: Your MySQL password.
   - `JWT_SECRET`: (Render auto-generates a secure 256-bit random string).
6. Click **Apply**. Render will build and deploy both services automatically.

---

## Option 2: Deploy via Railway (Easiest Full-Stack with Built-in MySQL)

Railway allows spinning up MySQL, Spring Boot, and React in a single unified project:

1. Log in to [Railway.app](https://railway.app) with your GitHub account.
2. Click **New Project** -> **Provision MySQL**.
3. In the same project, click **New** -> **GitHub Repo** -> select `MansoorSyed18/LifeGrid`.
4. In the settings of the LifeGrid service:
   - Root directory: `/backend`
   - Build command: Dockerfile (automatically detected from `backend/Dockerfile`).
   - Add Environment Variables:
     - `DB_URL`: `jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=Asia/Kolkata`
     - `DB_USERNAME`: `${{MySQL.MYSQLUSER}}`
     - `DB_PASSWORD`: `${{MySQL.MYSQLPASSWORD}}`
     - `JWT_SECRET`: A 64-character random string.
     - `PORT`: `8080`
5. In the same project, add another service from GitHub repo `LifeGrid`:
   - Root directory: `/frontend`
   - Build command: `npm install && npm run build`
   - Output directory: `dist`
   - Environment Variable: `VITE_API_URL` set to the backend service's public domain.
6. Railway will provision public HTTPS URLs for both services.

---

## Option 3: Deploy on Any Cloud VPS (Docker Compose)

To deploy on AWS EC2, DigitalOcean, Linode, or Hetzner:

1. SSH into your VPS.
2. Clone the repository:
   ```bash
   git clone https://github.com/MansoorSyed18/LifeGrid.git
   cd LifeGrid
   ```
3. Copy and edit the environment configuration:
   ```bash
   cp .env.example .env
   # Set your DB_PASSWORD and a strong JWT_SECRET in .env
   nano .env
   ```
4. Start the entire stack in the background:
   ```bash
   docker compose up -d --build
   ```
5. LifeGrid is now live:
   - Frontend: `http://<your-vps-ip>` (Port 80)
   - Backend API: `http://<your-vps-ip>:8080/api`
   - MySQL: `localhost:3306`

---

## Automated CI/CD (GitHub Actions)

Every push to branch `main` triggers `.github/workflows/ci-cd.yml` on GitHub Actions:
- Compiles Java 21 Spring Boot code.
- Executes all 43 automated unit tests.
- Packages production JAR.
- Builds production React frontend with Vite.
