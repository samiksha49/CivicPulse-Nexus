@echo off
setlocal
if exist "%~dp0.env" for /f "tokens=1,* delims==" %%A in ('findstr /B /R "^[A-Za-z_][A-Za-z0-9_]*=" "%~dp0.env"') do set "%%A=%%B"
if not defined DB_PASSWORD echo ERROR: DB_PASSWORD is not set. Copy .env.example to .env, set DB_PASSWORD, KEYCLOAK_ADMIN_PASSWORD and CIVIC_SIGNING_SECRET there, then re-run START_ALL_WINDOWS.bat.& exit /b 1
if not defined KEYCLOAK_ADMIN_PASSWORD echo ERROR: KEYCLOAK_ADMIN_PASSWORD is not set. Set it in .env - see .env.example.& exit /b 1
if not defined CIVIC_SIGNING_SECRET echo ERROR: CIVIC_SIGNING_SECRET is not set. Set it in .env - see .env.example.& exit /b 1
if not defined DB_USERNAME set DB_USERNAME=civic_user
if not defined CITIZEN_DB_URL set CITIZEN_DB_URL=jdbc:postgresql://localhost:5433/civic_citizen_db
if not defined GRIEVANCE_DB_URL set GRIEVANCE_DB_URL=jdbc:postgresql://localhost:5433/civic_grievance_db
if not defined DB_URL set DB_URL=jdbc:postgresql://localhost:5433/civic_service_db
if not defined WELFARE_DB_URL set WELFARE_DB_URL=jdbc:postgresql://localhost:5433/welfare_db
if not defined BUDGET_DB_URL set BUDGET_DB_URL=jdbc:postgresql://localhost:5433/budget_db
echo Starting infrastructure: PostgreSQL (5433), Kafka (9092) and Keycloak (8180)...
docker compose -f "%~dp0docker-compose.m3.yml" up -d
if errorlevel 1 echo WARNING: docker compose failed - is Docker Desktop running?
start "CivicPulse Citizen Service" cmd /k "cd /d %~dp0citizen-service && mvn spring-boot:run"
start "CivicPulse Grievance Service" cmd /k "cd /d %~dp0grievance-service && mvn spring-boot:run"
start "CivicPulse Service Management" cmd /k "cd /d %~dp0service-management-service && mvn spring-boot:run"
start "CivicPulse Welfare Service" cmd /k "cd /d %~dp0welfare-service && mvn spring-boot:run"
start "CivicPulse Budget Service" cmd /k "cd /d %~dp0budget-service && mvn spring-boot:run"
start "CivicPulse API Gateway" cmd /k "cd /d %~dp0api-gateway && mvn spring-boot:run"
start "CivicPulse Frontend" cmd /k "cd /d %~dp0frontend && npm install && npm run dev"
echo Started backend services, gateway and frontend in separate windows.
echo Frontend: http://localhost:5173  Gateway: http://localhost:8080
endlocal
