# OPD Mini-Module (Spring Boot + JPA + Angular + MySQL)

A clean, demo-ready Outpatient Department (OPD) mini-module covering **Patient Registration**, **Appointment Booking**, **Doctor Consultation Summary**, **Basic Login**, and **Sample Reports**.

---

## Project Structure

```text
opd/
├── backend/                     # Spring Boot 3.5.4 + JPA + Validation + MySQL/H2
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/opd/
│       │   │   ├── config/      # CORS (WebConfig) & Demo DataSeeder
│       │   │   ├── controller/  # REST Controllers (/api/patients, doctors, appointments, consultations, auth, reports)
│       │   │   ├── dto/         # Validated Request/Response Java Records
│       │   │   ├── entity/      # JPA Entities (Patient, Doctor, Appointment, Consultation)
│       │   │   ├── exception/   # GlobalExceptionHandler & Domain Exceptions
│       │   │   ├── repository/  # Spring Data JPA Repositories with JOIN FETCH queries
│       │   │   └── service/     # Business Logic & @Transactional Boundaries
│       │   └── resources/
│       │       ├── application.properties     # Default MySQL configuration
│       │       └── application-h2.properties  # Optional in-memory H2 profile
│       └── test/java/com/opd/OpdIntegrationTest.java
├── frontend/                    # Angular 19 Standalone Components UI
│   └── src/app/
│       ├── guards/              # authGuard protecting OPD routes
│       ├── interceptors/        # authInterceptor attaching Bearer token
│       ├── models/              # TypeScript interfaces matching backend DTOs
│       ├── pages/
│       │   ├── login/           # Basic Login screen
│       │   ├── patients/        # Patient Register/List + Name/Phone search
│       │   ├── appointments/    # Appointment Book/List (Today vs All) + Add New Doctor
│       │   ├── consultation/    # Doctor Vitals/Notes Form + Patient Consultation History
│       │   └── reports/         # Sample OPD KPI & Doctor Summary Reports (+ CSV/Print)
│       └── services/            # AuthService & OpdApiService
├── db/
│   ├── schema.sql               # MySQL 8 DDL
│   └── seed.sql                 # Initial MySQL demo seed data
└── docker-compose.yml           # Optional 1-command MySQL 8 container
```

---

## Functional Flow (Review Walkthrough)

1. **Basic Login (`/login`)**
   - Users sign in with demo credentials (`doctor / doctor123`, `reception / opd123`, or `admin / admin123`).
   - `AuthService` calls `POST /api/auth/login`, stores the session token in `localStorage`, and `authInterceptor` attaches `Authorization: Bearer <token>` on outgoing API calls.
2. **Patient Registration (`/patients`)**
   - Front desk / staff registers a patient with **Name**, **Gender**, **Age**, and **Phone Number**.
   - Staff can search patients in real time by **Name** or **Phone Number** (`GET /api/patients?search=...`).
   - Quick buttons on each patient row jump directly to **Book Appt** or **History** (completed consultations).
3. **Appointment Booking & Adding Doctors (`/appointments`)**
   - Select a registered patient, pick a doctor (or click **+ Add New Doctor** to save a new doctor via `POST /api/doctors`), and choose date/time (defaults to today).
   - Submitting calls `POST /api/appointments` and creates an appointment with status `SCHEDULED`.
   - The right panel defaults to **Today's Appointments** (`GET /api/appointments/today`) with a toggle for **All Appointments**.
   - Scheduled rows provide **Start Consultation** (routes to `/consultation/:appointmentId`) or **Cancel**.
4. **Doctor Consultation Summary (`/consultation`)**
   - Doctor selects a scheduled appointment (or arrives directly from Today's Appointments).
   - Enters vitals (**Blood Pressure** and **Temperature** required, plus optional **Pulse Rate**) and **Short Clinical Notes**.
   - Clicking **Mark Consultation Complete** calls `POST /api/consultations`, atomically saves the `Consultation` record and updates the `Appointment` status to `COMPLETED`.
   - The right panel (**Completed Consultations for Patient**) calls `GET /api/consultations/patient/{patientId}` to display all completed consultations for the chosen patient.
5. **Sample Reports (`/reports`)**
   - Displays live KPI counts (Total Patients, Today's Appointments, Pending Today, Completed Today, Total Consultations), Doctor-Wise Appointment Summary, and Recent Completed Consultations with **Export CSV** and **Print Report**.

---

## Code Flow (Backend Architecture)

```text
Angular Component -> OpdApiService (HttpClient) -> Spring @RestController
  -> @Valid DTO validation (GlobalExceptionHandler on errors)
  -> @Service (@Transactional business rules & state checks)
  -> JpaRepository (JOIN FETCH queries to avoid N+1 & LazyInitializationException)
  -> MySQL 8 (opd_db) -> Response DTO -> Angular Signal/Template Update
```

- **Key Transaction (`ConsultationService.completeConsultation`)**:
  1. Loads `Appointment` via `findByIdWithPatient`.
  2. Guards against duplicate completion (`409 Conflict` if already `COMPLETED` or `CANCELLED`).
  3. Persists `Consultation` (`@OneToOne` unique `appointment_id`) and sets `appointment.status = COMPLETED` inside a single `@Transactional` block.

---

## Running Locally

### 1. Start MySQL
Option A — Using Docker:
```bash
docker compose up -d
```
Option B — Local MySQL 8:
Ensure MySQL is running on `localhost:3306` (default credentials `root / root`, or override via `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`). `opd_db` is auto-created on startup, and `DataSeeder` populates sample patients, today's appointments, and completed consultations when empty.

### 2. Run Spring Boot Backend (Port `8080`)
```bash
cd backend
mvn spring-boot:run
```
*(Offline/No-MySQL demo fallback: `mvn spring-boot:run -Dspring-boot.run.profiles=h2` runs with an in-memory H2 database in MySQL compatibility mode.)*

Run automated backend tests:
```bash
cd backend
mvn test
```

### 3. Run Angular Frontend (Port `4200`)
```bash
cd frontend
npm install
npm start
```
Open `http://localhost:4200` and sign in on the login screen (e.g. `doctor / doctor123` or `reception / opd123`).
