# Milestone 3 implementation status

This archive adds the Milestone 3 Welfare & Budget Management implementation to the supplied Milestone 1/2 project.

## Added implementation
- Welfare Service on port 8084: schemes, eligibility, citizen lookup, beneficiary enrollment/status changes, compliance checks, two-step disbursement approval, audit logging, and Kafka event publishing after transaction commit.
- Budget Service on port 8085: department budgets, manual expenses, Kafka payment-event consumption, idempotent expense recording, audit logging, and utilization reports.
- Docker Compose file for local Kafka (KRaft) and Keycloak, with a realm/client/role import template.
- API Gateway on port 8080: routes for Citizen, Grievance, Service Management, Welfare and Budget APIs, plus development CORS for the Vite frontend.
- React screens: Welfare scheme cards, eligibility/enrollment, beneficiary list and status actions, payment compliance/disbursement, and budget utilization.
- Welfare eligibility unit tests and HTTP request examples.

## Important integration requirements
- Milestone 3 APIs require Keycloak realm `civicpulse` and realm roles `ADMIN`, `COMMISSIONER`, and `OFFICER`. Configure the `civicpulse-web` client and its redirect/web origins for `http://localhost:5173`.
- Start PostgreSQL databases `welfare_db` and `budget_db`; configure `DB_USERNAME`, `DB_PASSWORD`, `WELFARE_DB_URL`, and `BUDGET_DB_URL` as needed. The checked-in defaults are local lab defaults and should be changed to match your machine.
- Start Kafka on `localhost:9092`. Welfare creates topic `welfare.disbursement.paid` with 3 partitions.
- The Citizen Service response DTO in this project exposes `id`, `fullName`, `dateOfBirth`, and `wardNumber`; Welfare's CitizenDto matches those fields.
- Run all services and the end-to-end flow before presenting Milestone 3 as fully verified. This archive was statically inspected here; the current execution environment does not have Maven or JDK 25, and the npm package cache is offline, so Spring Boot compilation, the Vite production build, and live Kafka/Keycloak/PostgreSQL integration could not be run in this session. Run `VERIFY_MILESTONE_3.bat` on the Windows development laptop after network access is available for dependency installation.

## Preserved scope
Milestone 1 and Milestone 2 source folders and existing UI components were retained from the uploaded archive. No claim is made that the external infrastructure (Kafka or Keycloak) is installed or running on your laptop.


Milestone 4 has since been added in `reporting-service`; see `MILESTONE_4_STATUS.md`. The M3 Welfare Kafka topic and Budget consumer remain unchanged.
