# Dealer Training & Certification Portal

A small full-stack training/certification app, modeled on the kind of system
Ford's STARS (Standardized Training and Resource System) supports: employees
browse and enroll in training courses, track progress, and automatically
receive a certification on completion; admins manage the course catalog.

Built to close two specific gaps for a Ford application: hands-on **Angular**
frontend work and a real **GCP** deployment, on top of an existing Java/Spring
Boot backend background.

## Stack

- **Backend:** Java 17, Spring Boot 3, Spring Security (JWT auth), Spring Data
  JPA/Hibernate, PostgreSQL (H2 for local dev with zero setup)
- **Frontend:** Angular 18 (standalone components, signals, reactive forms)
- **Deployment target:** Google Cloud Run (backend) + Firebase Hosting
  (frontend) + Cloud SQL (Postgres)

## Architecture

```
Angular (Cloud Run / Firebase Hosting)
        │  REST + JWT
        ▼
Spring Boot API (Cloud Run)
        │  Spring Data JPA
        ▼
PostgreSQL (Cloud SQL) — or H2 in-memory for local dev
```

Core domain: `Employee` → enrolls in → `Course` → tracked via `Enrollment`
(progress %) → reaching 100% auto-issues a `Certification`.

## Running locally

### Backend

No database setup required for local dev — it uses an in-memory H2 database
by default and seeds a demo admin account and a few courses on startup.

```bash
cd backend
./mvnw spring-boot:run
```

API starts on `http://localhost:8080`. Demo admin login:
`admin@dealertraining.com` / `admin123`. Register any other account via the
UI for a regular employee login.

To use Postgres locally instead of H2:

```bash
docker compose up -d          # starts Postgres on localhost:5432
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

### Frontend

```bash
cd frontend
npm install
npm start
```

App starts on `http://localhost:4200` and talks to the backend at
`http://localhost:8080` (see `src/environments/environment.ts`).

## Running tests

```bash
cd backend
./mvnw test
```

## Deploying to GCP

### 1. Backend → Cloud Run + Cloud SQL

```bash
# One-time: create a Cloud SQL Postgres instance, then:
gcloud run deploy dealer-training-backend \
  --source backend \
  --region us-central1 \
  --set-env-vars SPRING_PROFILES_ACTIVE=postgres,DB_URL=jdbc:postgresql:///dealertraining,DB_USERNAME=postgres,DB_PASSWORD=<your-password> \
  --add-cloudsql-instances <project:region:instance> \
  --allow-unauthenticated
```

Copy the resulting service URL into `frontend/src/environments/environment.prod.ts`
(`apiBaseUrl`) and into `backend/.../config/SecurityConfig.java`
(`allowedOrigins`, once you know the frontend's deployed URL too).

### 2. Frontend → Firebase Hosting

```bash
cd frontend
npm run build -- --configuration production
npm install -g firebase-tools
firebase login
firebase init hosting   # point the public dir to dist/frontend/browser
firebase deploy
```

## What I'd build next

- Multi-language support for course content (STARS supports 32 languages —
  this is the natural next feature to mirror that)
- Role-based reporting dashboard for admins (completion rates by course/team)
- File/video attachments per course, stored in Cloud Storage
