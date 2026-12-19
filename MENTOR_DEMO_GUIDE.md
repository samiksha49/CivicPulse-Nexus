# Mentor Demonstration Guide — CivicPulse Nexus (Milestones 1 & 2)

## 60-second introduction
“My project is CivicPulse Nexus, a Smart Governance Platform for municipal administration. Milestone 1 manages citizen registration and public grievances. Milestone 2 adds certificate and permit services. The project uses Java, Spring Boot, PostgreSQL and React. Citizens can register and raise complaints, and they can also apply for certificates or trade licenses. Officers verify documents, and a Commissioner approves eligible applications. The system generates certificates and tracks permits.”

## Architecture
- React + Vite frontend: Dashboard, Citizens, Grievances, Services, Permits (5173).
- Citizen Service: REST API and citizen database (8081).
- Grievance Service: grievance workflow, SLA, escalation and audit history (8082).
- Service Management Service: applications, documents, approval, PDF certificates and permits (8083).
- PostgreSQL databases: `civic_citizen_db`, `civic_grievance_db`, `civic_service_db`.
- Vite proxy routes each API path to its backend service.

## Live demo order
1. Dashboard: show Milestone 1 citizen/grievance/SLA metrics and Milestone 2 application/certificate/permit metrics.
2. Citizens: register a demo citizen using dummy details.
3. Grievances: create, assign, update and resolve a complaint; show SLA and audit history.
4. Services → New Application: submit a Birth Certificate application with all required fields.
5. Approval Queue: upload a PDF or image proof. Select OFFICER and verify the document.
6. Select COMMISSIONER and approve the verified application.
7. Certificates: download the generated PDF and use Verify to check its stored hash/signature.
8. Submit a Trade License application, verify proof, approve it, then show Permits & Licenses and renewal.
9. Show application approval history.

## Milestone 2 workflow
`SUBMITTED → UNDER_VERIFICATION → VERIFIED → APPROVED → ISSUED`
A rejected application moves to `REJECTED` and cannot be approved. Only the COMMISSIONER demo role can approve. Documents are hashed with SHA-256 when uploaded.

## Important implementation boundaries to explain honestly
- This is a local development/demo implementation. The `X-Role` request header is a demonstration role selector, not production authentication. Keycloak/JWT integration is not enabled.
- Certificate integrity uses SHA-256 and HMAC. The RSA private/public-key signing design in the guide is not implemented in this local build.
- Kafka publishing and Spring Cloud Gateway are not enabled. The three backend services and Vite proxy are used locally.
- Milestone 2 dashboard values are live database counts. The brief's large monthly/annual throughput figures are targets, not generated test data.

## Before the meeting
- Start PostgreSQL. Create the three databases and grant access to `civic_user`.
- Start services on ports 8081, 8082 and 8083, then frontend on 5173.
- Keep all terminals open. Confirm each backend starts without database errors.
- Use dummy citizen details and sample documents only.


## Milestone 4 — Governance Analytics demo
1. Open the **Reports** item in the CivicPulse left navigation.
2. Explain that Reporting Service listens to Kafka events from grievance, service-management and welfare services. It does not call those services directly.
3. Show citizen satisfaction, service SLA, certificate revenue and welfare disbursement KPIs.
4. Show grievance filed/resolved/escalated totals, resolution rate, MTTR, department SLA performance and the last-seven-days trend.
5. Submit a feedback rating using an existing numeric Citizen ID, then show the satisfaction average refresh.
6. Select **Export CSV** to download the department report.
7. Keep the page open while resolving a grievance; the dashboard refreshes every 10 seconds.

Note: Analytics are based on events received after the reporting consumer starts, plus retained Kafka history for its consumer group. Use demo data and verify the end-to-end event flow on the presentation PC before quoting live KPI values.
