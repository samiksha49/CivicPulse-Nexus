# Milestone 4 — Reporting & Analytics

## Added to the supplied M1–M3 project
- New `reporting-service` on port 8087.
- Daily metric, department performance and feedback persistence.
- Kafka listeners for all governance event categories.
- Grievance Service producers for filed, escalated and resolved events; events are sent after the grievance transaction commits.
- Service Management producers for submitted applications and issued certificates.
- Welfare listener consumes the existing M3 JSON topic `welfare.disbursement.paid`, preserving Budget Service's independent consumer group.
- KPI summary, department list, 1–90 day trend, today's metrics, feedback endpoint and CSV export.
- React Governance Analytics page with ten-second refresh, grievance trend, department SLA view and citizen feedback form.
- API Gateway and Vite proxy routes for `/api/reports/**`.
- Combined Windows startup launcher includes Reporting Service.

## Local integration choices
- Existing M1 citizen IDs are numeric, so feedback uses a numeric `citizenId` rather than the UUID in the generic guide example.
- For the combined local build, Reporting Service defaults to the existing `civic_grievance_db` and creates its own reporting tables there. `REPORTING_DB_URL` can point to a dedicated database if one is created.
- M3 welfare event format is JSON on `welfare.disbursement.paid`; M4 consumes the actual event structure instead of the different illustrative topic/format shown in the guide.

## Verification status
Source integration and configuration have been added. This build environment does not have Maven/JDK 25 available, so Java compilation and live Kafka/PostgreSQL/Keycloak integration cannot be certified here. Run `VERIFY_MILESTONE_4.bat` and the end-to-end checks on the Windows development PC before presenting the entire four-milestone build as fully verified.
