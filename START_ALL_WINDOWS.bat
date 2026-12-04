@echo off
setlocal
start "CivicPulse Citizen Service" cmd /k "cd /d %~dp0citizen-service && mvn spring-boot:run"
start "CivicPulse Grievance Service" cmd /k "cd /d %~dp0grievance-service && mvn spring-boot:run"
start "CivicPulse Service Management" cmd /k "cd /d %~dp0service-management-service && mvn spring-boot:run"
start "CivicPulse Frontend" cmd /k "cd /d %~dp0frontend && npm install && npm run dev"
echo Started all four components in separate windows.
