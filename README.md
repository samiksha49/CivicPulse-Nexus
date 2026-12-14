# CivicPulse Nexus — Combined Milestones 1, 2 & 3

Smart Governance Platform for Citizen, Grievance, Certificate and Permit Management.

This ZIP combines the supplied Milestone 1 and Milestone 2 source project with the Milestone 3 Welfare and Budget services, API Gateway routes, database migrations, and React screens.

## Included modules

### Milestone 3 — Welfare & Budget Management
- Welfare schemes with create/list/activate/close and scheme summaries.
- Citizen lookup through the Milestone 1 Citizen Service; eligibility checks use age, scheme dates, and declared income.
- Beneficiary enrollment, activation/suspension, and paged search.
- Six-rule payment compliance check, officer-created PENDING payment, commissioner approval, four-eyes check, and immutable audit inserts.
- Kafka event `welfare.disbursement.paid` published only after the Welfare transaction commits.
- Budget Service consumes payment events, records idempotent expenses, updates department spending, and generates utilization reports with HEALTHY/WATCH/CRITICAL status.
- React screens for welfare schemes, eligibility/enrollment, beneficiary management, disbursements, and budget utilization.
- API Gateway on port 8080 routes the existing service APIs plus Welfare and Budget APIs.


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
Java 25, Spring Boot 4.0.1, Spring Cloud Gateway 2025.1.0, Maven, PostgreSQL, React 19, Vite, Apache Kafka and Keycloak (Milestone 3).

## Requirements
- JDK 25 and Maven 3.9+
- Node.js 22+ and npm
- PostgreSQL 17/18
- Kafka 3.7+ (KRaft) for Milestone 3
- Keycloak 24+ for Milestone 3 JWT authentication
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

The Milestone 2 service creates its six tables automatically from `schema.sql` at startup. It uses the `civic_user` account with credentials read from the `DB_USERNAME` and `DB_PASSWORD` environment variables (see `.env.example`). Set them in the terminal — or via a local `.env` loaded by `START_ALL_WINDOWS.bat` — before starting each backend. Do not commit real passwords.

## Milestone 3 database and infrastructure setup

Create `welfare_db` and `budget_db` as the PostgreSQL superuser, then grant the app user access. If the databases already exist, do not create them again; just check schema permissions.

```sql
CREATE DATABASE welfare_db OWNER civic_user;
CREATE DATABASE budget_db OWNER civic_user;
```

In each database, run:

```sql
GRANT ALL ON SCHEMA public TO civic_user;
```

Set `DB_USERNAME` and `DB_PASSWORD` in each terminal before starting the services (or copy `.env.example` to a local `.env` and fill in your values; `START_ALL_WINDOWS.bat` loads it). There are no password defaults in the YAML files. Do not paste passwords into chat or commit them.

For Milestone 3, start Kafka and Keycloak with Docker Compose from the project root:

```powershell
Copy-Item .env.example .env
# Edit .env and change the local DB and Keycloak admin passwords first
docker compose -f docker-compose.m3.yml up -d
```

This starts Kafka at `localhost:9092` and Keycloak at `localhost:8180`. The included Keycloak realm import creates realm `civicpulse`, the public client `civicpulse-web`, and realm roles `ADMIN`, `COMMISSIONER`, and `OFFICER`. Open `http://localhost:8180`, sign in to the Keycloak admin console using the bootstrap admin credentials you configured, and create test users with one realm role each. Change the sample admin password before using the environment beyond local testing.

Welfare creates topic `welfare.disbursement.paid` with 3 partitions. PostgreSQL remains the local Windows service and must be running with both M3 databases created.

The frontend reads optional `VITE_KEYCLOAK_URL`, `VITE_KEYCLOAK_REALM`, and `VITE_KEYCLOAK_CLIENT_ID` environment values; defaults are shown in `.env.example`.

## Start the project

Start PostgreSQL, Kafka and Keycloak first. Then start the backend services, API Gateway, and frontend. Keep the backend terminals open while using the frontend. Start each service separately if you want to see its logs:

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

**Terminal 4 — Welfare Service (8084)**
```powershell
cd welfare-service
$env:DB_USERNAME="civic_user"
$env:DB_PASSWORD="YOUR_LOCAL_PASSWORD"
mvn spring-boot:run
```

**Terminal 5 — Budget Service (8085)**
```powershell
cd budget-service
$env:DB_USERNAME="civic_user"
$env:DB_PASSWORD="YOUR_LOCAL_PASSWORD"
mvn spring-boot:run
```

**Terminal 6 — API Gateway (8080)**
```powershell
cd api-gateway
mvn spring-boot:run
```

**Terminal 7 — React frontend (5173)**
```powershell
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. `START_ALL_WINDOWS.bat` opens the service terminals after you have started PostgreSQL, Kafka and Keycloak; use manual commands if your database password is not the default.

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

- Milestone 1 and Milestone 2 retain their existing local-demo authentication behavior. Milestone 2's `X-Role` header is a demo role header, not production authentication. Milestone 3 Welfare and Budget APIs validate Keycloak JWTs and realm roles.
- Certificate integrity uses SHA-256 plus an HMAC signature secret configured by `CIVIC_SIGNING_SECRET`. This is an integrity check for the local demo, not the RSA public-key digital-signature flow described as the production target in the guide.
- Kafka and the API Gateway are now included for the Milestone 3 payment-event flow. They are not retrofitted as production authentication for the older Milestone 1/2 services.
- Milestone 3 code and configuration have been added, but live PostgreSQL/Kafka/Keycloak integration and full builds must be verified on the development laptop before presenting it as complete.
- The permit expiry scheduler runs daily at 1 AM. For a quick local test, update the `@Scheduled` cron temporarily.
- The PDF guide's 24.7K monthly applications, 2.4-day average and 847K annual certificates are project brief targets, not live generated metrics. Dashboard cards show actual database records.
- Use a strong local signing secret and database password. Do not deploy this demo configuration to production.

## Milestone 3 - Welfare & Budget Management

- Welfare Service: `http://localhost:8084`
- Budget Service: `http://localhost:8085`
- API Gateway: `http://localhost:8080`
- Welfare APIs: `/api/welfare/**`
- Budget APIs: `/api/budgets/**`
- Kafka topic: `welfare.disbursement.paid` (department is the message key)
- Databases: `welfare_db` and `budget_db`

See `MILESTONE_3_STATUS.md` for required local infrastructure and verification notes. Run `VERIFY_MILESTONE_3.bat` after Maven/Node dependencies are available to build the two services, gateway, and frontend.
