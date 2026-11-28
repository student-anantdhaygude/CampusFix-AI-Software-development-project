<<<<<<< HEAD
# CampusFix AI — Smart Campus Issue Management System

A full-stack college issue/maintenance reporting application.

## Technology used
- Frontend: HTML, CSS, JavaScript, React.js
- Frontend development runtime/tooling: Node.js + npm (Vite)
- Backend: Java + Spring Boot REST API
- Database: MySQL (SQL)
- One AI integration: OpenAI API (optional; app still works without an API key)

No Python, PHP, MongoDB, Firebase, or Node/Express backend is used. Spring Boot is the only application backend.

## Requirements
- Node.js and npm
- Java 17 or newer
- MySQL Server

## 1. Create the database
Open MySQL Workbench or the MySQL command line and run:

```sql
CREATE DATABASE campusfix;
```

## 2. Configure backend
Edit `backend/src/main/resources/application.properties` and set your MySQL username/password. The default is `root` with an empty password.

Optional OpenAI setup (recommended for AI categorization):
- Windows PowerShell: `$env:OPENAI_API_KEY="your_api_key"`
- macOS/Linux: `export OPENAI_API_KEY="your_api_key"`

The AI feature uses OpenAI's Responses API. If the key is not configured, a local rule-based fallback categorizes the complaint, so the project remains usable.

## 3. Run Spring Boot REST API
From the `backend` directory:

```bash
mvn spring-boot:run
```

API base URL: `http://localhost:8080/api`

The first run creates the `issues` table automatically using JPA.

## 4. Run React frontend
Open another terminal, go to `frontend`:

```bash
npm install
npm run dev
```

Open the local URL printed by Vite (normally `http://localhost:5173`).

## Demo workflow
1. Open the app and submit a campus issue.
2. The backend stores it in MySQL and returns an AI category and suggested action.
3. Use the dashboard filters to find issues.
4. Change the status or priority from the issue card.

## REST endpoints
- `GET /api/issues` — list issues; optional `?status=OPEN` and `?q=wifi`
- `GET /api/issues/{id}` — issue details
- `POST /api/issues` — create issue
- `PATCH /api/issues/{id}` — update status/priority
- `DELETE /api/issues/{id}` — delete issue
- `GET /api/dashboard` — dashboard summary
- `POST /api/ai/analyze` — analyze issue text with OpenAI (or fallback)

## Notes
This is a portfolio/demo project, not a production-ready system. Before production use, add proper authentication, authorization, rate limiting, audit logs, and secure secret management. Do not commit API keys or database passwords.
=======
# CampusFix-AI-Software-development-project
AI-Powered Smart Campus Issue Management System
>>>>>>> 50aafe66f5b7fb19b7fdb867b128f41185d5dea6
