# CivicPulse Nexus — Combined Milestones 1 & 2

Smart Governance Platform for Citizen, Grievance, Certificate and Permit Management.

This ZIP combines the supplied Milestone 1 source project with a new Milestone 2 Service Management Service and integrated React screens.

## Included modules

### Milestone 1 — Citizen & Grievance Management
- Citizen registration, validation and duplicate checks.
- Grievance registration, citizen verification, officer assignment and status workflow.
- SLA calculation, scheduled/manual escalation up to Level 3 and audit history.
- Dashboard, citizen screen and grievance screen.

### Milestone 2 — Certificate & Permit Management
- Service applications for Birth, Death, Income and Residence Certificates and Trade Licenses.
- Application numbering, required-field validation and duplicate active-application checks.
- Document upload (PDF/image, max 5 MB), SHA-256 file hashing and officer verification/rejection.
- Approval workflow: SUBMITTED → UNDER_VERIFICATION → VERIFIED → APPROVED → ISSUED; rejection is terminal.
- Commissioner-only approval enforced by the API role header for the local demo.
- PDF certificate generation, integrity hash/signature check, public verification endpoint and download logging.
- Trade license permit creation, validity tracking, expiry status scheduler and one-year renewal.
- Approval history and dashboard counts.

## Technology
Java 25, Spring Boot 4.0.1, Maven, PostgreSQL, React 19, Vite and OpenPDF.

## Requirements
- JDK 25 and Maven 3.9+
- Node.js 22+ and npm
- PostgreSQL 17/18
- VS Code (recommended)

## Database setup

Milestone 1 databases are `civic_citizen_db` and `civic_grievance_db`. Follow `database/setup.sql` if you have not created them already.

Create the Milestone 2 database once, as a PostgreSQL superuser:

```sql
CREATE DATABASE civic_service_db OWNER civic_user;
GRANT ALL PRIVILEGES ON DATABASE civic_service_db TO civic_user;
```

Then open `civic_service_db` and grant schema access if required:

```sql
GRANT ALL ON SCHEMA public TO civic_user;
```

The Milestone 2 service creates its six tables automatically from `schema.sql` at startup. It uses the same `civic_user` account and defaults to `civic_pass`. If your local password differs, set `DB_USERNAME` and `DB_PASSWORD` in the terminal before starting each backend. Do not commit real passwords.

## Start the project

Keep the backend terminals open while using the frontend. Start each service separately if you want to see its logs:

**Terminal 1 — Citizen Service (8081)**
```powershell
cd citizen-service
$env:DB_USERNAME="civic_user"
$env:DB_PASSWORD="YOUR_LOCAL_PASSWORD"
mvn spring-boot:run
```

**Terminal 2 — Grievance Service (8082)**
```powershell
cd grievance-service
$env:DB_USERNAME="civic_user"
$env:DB_PASSWORD="YOUR_LOCAL_PASSWORD"
mvn spring-boot:run
```

**Terminal 3 — Service Management Service (8083)**
```powershell
cd service-management-service
$env:DB_USERNAME="civic_user"
$env:DB_PASSWORD="YOUR_LOCAL_PASSWORD"
mvn spring-boot:run
```

**Terminal 4 — React frontend (5173)**
```powershell
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. `START_ALL_WINDOWS.bat` opens four terminal windows, but use the manual commands above if your database password is not the default.

## Milestone 2 demo flow

1. Register a citizen in the Milestone 1 Citizens screen.
2. Open Services → New Application and submit a Birth Certificate or Trade License request.
3. Open Approval Queue, select the application, upload a PDF/image proof.
4. Select role OFFICER and verify the uploaded document. The application becomes VERIFIED when all uploaded documents are verified.
5. Change the demo role to COMMISSIONER and choose Approve & Issue.
6. For certificate requests, open Certificates, download the generated PDF and run Verify.
7. For Trade License, open Permits & Licenses and demonstrate validity and renewal.
8. Show application history and dashboard counts.

Use dummy citizen and document data only. Do not upload real Aadhaar or sensitive documents.

## Milestone 2 API overview

- `GET/POST /api/v1/applications`
- `POST /api/v1/applications/{number}/documents`
- `GET /api/v1/applications/{number}/documents`
- `PUT /api/v1/documents/{id}/verify`
- `POST /api/v1/applications/{number}/decision`
- `GET /api/v1/applications/{number}/history`
- `GET /api/v1/certificates`
- `GET /api/v1/certificates/{number}/download`
- `GET /api/v1/certificates/{number}/verify`
- `GET /api/v1/permits`
- `POST /api/v1/permits/{number}/renew`
- `GET /api/v1/dashboard/summary`
- `GET /api/v1/health`

Swagger UI: http://localhost:8083/swagger-ui.html

## Important implementation notes

- The Milestone 2 application is a local development/demo implementation. `X-Role` is a demo role header, not production authentication. Keycloak/JWT integration is not enabled in this combined ZIP.
- Certificate integrity uses SHA-256 plus an HMAC signature secret configured by `CIVIC_SIGNING_SECRET`. This is an integrity check for the local demo, not the RSA public-key digital-signature flow described as the production target in the guide.
- Kafka event publishing and a Spring Cloud Gateway are not enabled in this local combined build. They remain integration work for a production/higher milestone setup.
- The permit expiry scheduler runs daily at 1 AM. For a quick local test, update the `@Scheduled` cron temporarily.
- The PDF guide's 24.7K monthly applications, 2.4-day average and 847K annual certificates are project brief targets, not live generated metrics. Dashboard cards show actual database records.
- Use a strong local signing secret and database password. Do not deploy this demo configuration to production.
