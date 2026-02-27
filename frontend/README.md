# ITP System Frontend

A professional React frontend for the **Internship Training & Placement (ITP)** System, built to integrate with the Spring Boot backend.

## Tech Stack

- **React 19** + **Vite 6** — Fast dev server with HMR
- **React Router 7** — Client-side routing
- **Axios** — HTTP client with JWT interceptors
- **Recharts** — Charts for progress and readiness
- **Lucide React** — Beautiful, consistent icons
- **CSS Custom Properties** — Calm, professional design system

## Getting Started

### Prerequisites

- Node.js 18+
- The backend running on `http://localhost:8080`

### Install & Run

```bash
cd frontend
npm install
npm run dev
```

The app will start at **http://localhost:3000** with API calls proxied to the backend.

### Build for Production

```bash
npm run build
npm run preview
```

## Pages

| Route           | Page          | Description                                          |
|-----------------|---------------|------------------------------------------------------|
| `/login`        | Login         | Email/password authentication with JWT               |
| `/`             | Dashboard     | Overview with readiness score, stats, charts          |
| `/profile`      | Profile       | Student academic & coding platform info               |
| `/progress`     | Progress      | LeetCode sync, problem stats, streak, charts          |
| `/readiness`    | Readiness     | Score ring, breakdown, radar chart, history, formula   |
| `/applications` | Applications  | View/create applications with status tracking          |
| `/skills`       | Skills        | Full CRUD for skill inventory with proficiency levels  |

## Design System

Calm, professional theme using:

- **Primary:** Steel Blue (#4F6D7A)
- **Accent:** Teal (#56A3A6)
- **Background:** Subtle blue-white (#F5F8FA)
- **Typography:** Inter font family
- Soft shadows, generous spacing, smooth transitions

## Demo Credentials

```
Email:    alice.johnson@example.com
Password: $2b$12$alice_hash_demo
```

## Project Structure

```
src/
├── api/                  # Axios instance + API functions
│   ├── axios.js
│   ├── auth.js
│   └── student.js
├── components/
│   └── Layout/           # Sidebar, Header, Layout wrapper
├── context/
│   └── AuthContext.jsx    # JWT auth state management
├── pages/
│   ├── Login.jsx
│   ├── Dashboard.jsx
│   ├── Profile.jsx
│   ├── Progress.jsx
│   ├── Readiness.jsx
│   ├── Applications.jsx
│   └── Skills.jsx
├── styles/
│   └── global.css        # Design system tokens + utilities
├── App.jsx               # Route definitions
└── main.jsx              # Entry point
```
