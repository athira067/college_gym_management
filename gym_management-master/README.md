# 🏋️ Fitness Centre - Gym Trainer Portal

A full-stack Micro Frontend (Module Federation) application for managing gym operations.

## Architecture Overview

```
gym_trainer/
├── backend/          → Spring Boot (Java 17, MongoDB) — Port 8080
└── frontend/         → Angular 16 Micro-Frontend Workspace
    ├── projects/shell/           → Host Shell App       — Port 4200
    └── projects/trainer-portal/ → Trainer Portal MFE   — Port 4201
```

## Prerequisites

| Tool | Version |
|------|---------|
| Java | 17+ |
| Maven | 3.8+ |
| Node.js | 18+ |
| Angular CLI | 16.x (`npm install -g @angular/cli@16`) |
| MongoDB | Running on `localhost:27017` |

---

## 🚀 Quick Start

### 1. Start MongoDB
Make sure MongoDB is running locally on port **27017**.

### 2. Start the Backend
```bash
cd backend

# If Maven is installed:
mvn spring-boot:run

# The backend auto-seeds the database on first run
# API available at: http://localhost:8080/api
```

### 3. Start the Frontend (Both Apps at Once)
```bash
cd frontend
npm install
npm run run:all
```

This starts both apps simultaneously:
- **Shell** → [http://localhost:4200](http://localhost:4200)
- **Trainer Portal (remote)** → [http://localhost:4201](http://localhost:4201)

### Alternatively — Start Each App Individually
```bash
# Terminal 1 — Start the remote (trainer-portal) FIRST
npm run serve:remote

# Terminal 2 — Start the shell (host)
npm run serve:shell
```

> ⚠️ **Important:** Always start the `trainer-portal` remote (port 4201) **before** the `shell` (port 4200) when using Module Federation.

---

## 🔑 Login Credentials (Demo)

| Role | Email | Redirect |
|------|-------|---------|
| Trainer | `trainer@fitness.com` | Trainer Dashboard |
| Member | `member@fitness.com` | Member Portal |

**Password**: Any non-empty string (demo mode).

---

## 📡 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/dashboard/stats` | Dashboard statistics |
| GET | `/api/dashboard/activity` | Today's gym activity |
| POST | `/api/checkin` | Check In / Check Out |

### Check-In/Out Payload
```json
{
  "memberId": "M101",
  "action": "IN"   // or "OUT"
}
```

---

## 🧩 Module Federation Wiring

| App | Role | Port | remoteEntry |
|-----|------|------|------------|
| `shell` | Host | 4200 | N/A |
| `trainer-portal` | Remote | 4201 | `http://localhost:4201/remoteEntry.js` |

The shell loads the trainer-portal dashboard via:
```
http://localhost:4200/trainer-dashboard → loads from → http://localhost:4201/remoteEntry.js
```

---

## 🗄️ Database Seeding

On first startup, `DatabaseInitializer.java` seeds MongoDB with:
- **1,248 members** (M101–M1248)
- **342 today's check-in records** (48 currently inside, 3 overdue)

This matches the mock data displayed in the dashboard stats cards.

---

## 🏗️ Tech Stack

### Frontend
- Angular 16 + Module Federation (`@angular-architects/module-federation`)
- Tailwind CSS 3 (dark theme with custom `gymDark` / `gymAccent` tokens)
- Google Fonts: Outfit + Inter

### Backend
- Spring Boot 3.2.5
- Spring Data MongoDB
- Lombok
- Java 17
