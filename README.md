# Dealer Training & Certification Portal

A small full-stack training/certification app, modeled on the kind of system
Ford's STARS (Standardized Training and Resource System) supports: employees
browse and enroll in training courses, track progress, and automatically
receive a certification on completion; admins manage the course catalog.

Built to close two specific gaps for a Ford application: hands-on **Angular**
frontend work and a real **GCP** deployment, on top of an existing Java/Spring
Boot backend background.

## Live Deployment

- **Frontend:** https://dealer-training-portal-skk.web.app
- **Backend API:** https://dealer-training-backend-cwnukz5z5q-uc.a.run.app

Deployed on Google Cloud: Cloud Run (backend), Cloud SQL for PostgreSQL
(database), Firebase Hosting (frontend).

Demo admin login: `admin@dealertraining.com` / `admin123`, or register a new
employee account directly in the app.

## Stack

- **Backend:** Java 17, Spring Boot 3, Spring Security (JWT auth), Spring Data
  JPA/Hibernate, PostgreSQL (H2 for local dev with zero setup)
- **Frontend:** Angular 18 (standalone components, signals, reactive forms)
- **Deployment:** Google Cloud Run + Cloud SQL + Firebase Hosting

## Architecture

Angular (Firebase Hosting)
│ REST + JWT
▼
Spring Boot API (Cloud Run)
│ Spring Data JPA (Cloud SQL socket connector)
▼
PostgreSQL (Cloud SQL) — or H2 in-memory for local dev

Core domain: `Employee` → enrolls in → `Course` → tracked via `Enrollment`
(progress %) → reaching 100% auto-issues a `Certification`.

## Running locally

### Backend

No database setup required for local dev — it uses an in-memory H2 database
by default and seeds a demo admin account and a few courses on startup.

```bash
cd backend
mvn spring-boot:run
```

API starts on `http://localhost:8080`.

To use Postgres locally instead of H2:

```bash
docker compose up -d          # starts Postgres on localhost:5432
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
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
mvn test
```

## Deploying to GCP (what's actually running above)

### Backend → Cloud Run + Cloud SQL

```bash
gcloud sql instances create dealer-training-db \
  --database-version=POSTGRES_16 --edition=ENTERPRISE --tier=db-f1-micro \
  --region=us-central1 --storage-size=10GB --storage-auto-increase

gcloud sql users set-password postgres --instance=dealer-training-db --password=<password>
gcloud sql databases create dealertraining --instance=dealer-training-db

gcloud run deploy dealer-training-backend \
  --source backend \
  --region us-central1 \
  --allow-unauthenticated \
  --add-cloudsql-instances <project>:us-central1:dealer-training-db \
  --set-env-vars SPRING_PROFILES_ACTIVE=postgres,DB_URL="jdbc:postgresql:///dealertraining?cloudSqlInstance=<project>:us-central1:dealer-training-db&socketFactory=com.google.cloud.sql.postgres.SocketFactory",DB_USERNAME=postgres,DB_PASSWORD=<password>
```

### Frontend → Firebase Hosting

```bash
cd frontend
npm run build -- --configuration production
firebase deploy --only hosting
```

Both services' URLs must be cross-wired: the frontend's
`environment.prod.ts` needs the backend's Cloud Run URL, and the backend's
`SecurityConfig.java` CORS allow-list needs the frontend's Firebase URL.

## Notable issues hit and fixed during deployment

Real deployment surfaces real problems — worth documenting rather than
hiding:

- **Lombok + JDK 24 incompatibility** — `ExceptionInInitializerError` at
  compile time. Fixed by pinning Lombok to a JDK24-compatible version and
  explicitly wiring it as a Maven annotation processor (JDK 23+ no longer
  runs annotation processing by default).
- **Hibernate lazy-loading + Jackson serialization** — enrollment endpoints
  returned HTTP 500 because Jackson tried to serialize Hibernate's internal
  lazy-proxy objects directly. Fixed with `jackson-datatype-hibernate6`.
  Also removed the password hash from API responses (`@JsonIgnore`) while
  fixing this, since raw entities were being serialized directly.
- **GCP project/billing propagation delays** — Cloud SQL instance creation
  intermittently failed with a generic `INTERNAL_ERROR` immediately after
  enabling the SQL Admin API; resolved by retrying after a short wait.
- **Firebase project linking** — `firebase init` returned a 403 when adding
  Firebase to an existing (non-Firebase-created) GCP project via the CLI;
  resolved by linking through the Firebase Console directly.
- **CORS + stale build cache** — after wiring the real backend URL into
  `environment.prod.ts`, the production build kept emitting an identical
  output hash, meaning the change wasn't actually recompiling — traced to
  the source file not having actually saved. Confirmed via `grep`-ing the
  compiled bundle for the target string, which is a reliable way to check
  what Angular's build actually captured vs. what you think you edited.

## What I'd build next

- Multi-language support for course content (STARS supports 32 languages —
  this is the natural next feature to mirror that)
- Role-based reporting dashboard for admins (completion rates by course/team)
- File/video attachments per course, stored in Cloud Storage
- Replace direct entity serialization with proper response DTOs
