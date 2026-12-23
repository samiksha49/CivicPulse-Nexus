# CivicPulse Nexus — Combined Milestones 1, 2, 3 & 4

**Smart Governance Platform** for citizen registration, grievance redressal, certificates and permits, welfare, budgets, and governance analytics.

This folder combines the uploaded M1–M3 project with Milestone 4 Reporting & Analytics. Existing M1–M3 service folders and screens are retained; M4 adds a reporting microservice and a Governance Analytics screen.

## Modules and ports

| Module | Milestone | Port | Purpose |
|---|---:|---:|---|
| API Gateway | Shared | 8080 | Routes APIs to backend services |
| Citizen Service | M1 | 8081 | Citizen registration and lookup |
| Grievance Service | M1 | 8082 | Grievances, assignment, SLA and escalation |
| Service Management | M2 | 8083 | Certificates, document verification, permits and renewals |
| Welfare Service | M3 | 8084 | Schemes, eligibility, beneficiaries and disbursements |
| Budget Service | M3 | 8085 | Department budgets, expenses and utilization |
| Reporting Service | M4 | 8087 | KPI aggregation, department performance, trends, feedback and CSV |
| React + Vite frontend | Shared | 5173 | Combined citizen/governance interface |

## Milestone 4 additions

- Reporting Service with PostgreSQL-backed daily metrics, department statistics and citizen feedback.
- Kafka listeners for grievance filed, escalated and resolved events; application submitted and certificate issued events; and the actual M3 topic `welfare.disbursement.paid`.
- Grievance Service now publishes M4 events after its database transaction commits.
- Service Management publishes application-submitted and certificate-issued events.
- Governance KPIs: citizen satisfaction, SLA compliance, revenue collected, welfare disbursed, grievances filed/resolved/escalated, resolution rate, average resolution hours (MTTR), applications submitted and certificates issued.
- Department SLA performance and a seven-day grievance trend.
- Feedback form, automatic ten-second refresh and CSV export.
- API endpoints: `/api/reports/summary`, `/departments`, `/trend?days=7`, `/today`, `/feedback` and `/export`.

**Integration note:** The supplied M3 implementation publishes a JSON event to `welfare.disbursement.paid`. The M4 listener consumes that exact existing topic and reads its `amount` field. It does not replace the M3 topic or change Budget Service's consumer.

## Requirements

- JDK 25 and Maven 3.9+
- Node.js 22+ and npm
- PostgreSQL 17/18 with the existing M1–M3 databases and `civic_user` account
- Docker Desktop for Kafka and Keycloak

## One-command startup (Windows)

1. Open the project root folder.
2. Expand the folder/file, if required.
3. Run `START_ALL_WINDOWS.bat` in Terminal.

On first run, the script creates `.env` from `.env.example` and asks you to set your own PostgreSQL and Keycloak admin passwords. This is a one-time local setup; `.env` is ignored by Git and must not be shared. The script starts Kafka and Keycloak with Docker Compose, then opens separate windows for all six backend services (including Reporting), the API Gateway and frontend.

PostgreSQL is the existing local Windows service and must be running. The five existing databases are expected to be present:
`civic_citizen_db`, `civic_grievance_db`, `civic_service_db`, `welfare_db`, and `budget_db`.

Reporting uses the existing `civic_grievance_db` in this combined local build and creates its own `dashboard_metrics`, `department_stats` and `feedback` tables there. To use a separate reporting database, set `REPORTING_DB_URL` in `.env` to that database's JDBC URL and create/grant that database once.

Open `http://localhost:5173`, sign in through Keycloak for M3 screens, and select **Reports** for Milestone 4. The reporting API can also be checked at `http://localhost:8087/api/reports/summary`.

## Manual service startup

If you prefer separate terminals, start PostgreSQL and run:

```powershell
docker compose -f docker-compose.m3.yml up -d
```

Then start each module with `mvn spring-boot:run` from its folder, including `reporting-service`. Start the frontend with `npm install` (first run only) and `npm run dev` from `frontend`.

## Milestone 4 event formats

- `grievance-filed`: grievance ID
- `grievance-escalated`: grievance ID
- `grievance-resolved`: `id:department:withinSla:hours`
- `application-submitted`: application ID
- `certificate-issued`: `certificateNumber:fee`
- `welfare.disbursement.paid`: existing M3 JSON `DisbursementPaidEvent`

Kafka retains events while Reporting Service is offline. The reporting consumer uses its own group (`civicpulse-reporting`) so Budget Service continues receiving the same welfare payment events independently.

## Verification

Run `VERIFY_MILESTONE_4.bat` from the root to build and test Reporting Service, then build the frontend. `VERIFY_MILESTONE_3.bat` remains available for the M3 checks. Build success does not replace a full live end-to-end test against your local PostgreSQL, Kafka and Keycloak instances.

Use dummy citizen and document data only. Do not upload real Aadhaar or other sensitive documents. Do not commit `.env`, passwords or signing secrets.
