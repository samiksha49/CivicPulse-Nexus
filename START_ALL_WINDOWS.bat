@echo off
setlocal
cd /d "%~dp0"
title CivicPulse Nexus - Start All Milestones

echo ============================================================
echo  CIVICPULSE NEXUS - MILESTONES 1, 2, 3 AND 4
echo ============================================================
echo.

if not exist ".env" (
  echo Creating your local .env file from .env.example...
  copy ".env.example" ".env" >nul
  echo.
  echo IMPORTANT: Open .env once and set DB_PASSWORD and
  echo KEYCLOAK_ADMIN_PASSWORD to the credentials on this PC.
  echo Then run START_ALL_WINDOWS.bat again.
  pause
  exit /b 1
)

for /f "usebackq eol=# tokens=1,* delims==" %%A in (".env") do (
  if not "%%A"=="" set "%%A=%%B"
)

if "%DB_PASSWORD%"=="" (
  echo DB_PASSWORD is missing in .env.
  pause
  exit /b 1
)
if "%DB_PASSWORD%"=="change-this-local-password" (
  echo Please replace the sample DB_PASSWORD in .env with your local PostgreSQL password.
  pause
  exit /b 1
)
if "%KEYCLOAK_ADMIN_PASSWORD%"=="change-this-admin-password" (
  echo Please replace the sample KEYCLOAK_ADMIN_PASSWORD in .env before starting.
  pause
  exit /b 1
)

where docker >nul 2>nul
if errorlevel 1 (
  echo Docker Desktop is required for Kafka and Keycloak. Start Docker Desktop and retry.
  pause
  exit /b 1
)
where mvn >nul 2>nul
if errorlevel 1 (
  echo Maven is not on PATH. Install/configure Maven and retry.
  pause
  exit /b 1
)
where npm >nul 2>nul
if errorlevel 1 (
  echo Node.js and npm are required for the frontend.
  pause
  exit /b 1
)

echo Checking local PostgreSQL Windows service...
powershell -NoProfile -ExecutionPolicy Bypass -Command "$svc=Get-Service -Name 'postgresql*' -ErrorAction SilentlyContinue | Select-Object -First 1; if($svc -and $svc.Status -ne 'Running'){try{Start-Service -Name $svc.Name -ErrorAction Stop; Write-Output 'PostgreSQL started.'}catch{Write-Output 'Could not start PostgreSQL automatically; please start its Windows service.'}} elseif($svc){Write-Output 'PostgreSQL is already running.'} else {Write-Output 'PostgreSQL service was not found; please start PostgreSQL manually.'}"
echo.
echo Starting Kafka and Keycloak...
docker compose -f docker-compose.m3.yml up -d
if errorlevel 1 (
  echo Docker infrastructure did not start. Check Docker Desktop.
  pause
  exit /b 1
)

echo Waiting 30 seconds for Kafka and Keycloak...
timeout /t 30 /nobreak >nul

echo Starting all six backend services, API Gateway and frontend...
start "CivicPulse Citizen Service 8081" cmd /k ""%~dp0RUN_MODULE_WINDOWS.bat" citizen-service"
start "CivicPulse Grievance Service 8082" cmd /k ""%~dp0RUN_MODULE_WINDOWS.bat" grievance-service"
start "CivicPulse Service Management 8083" cmd /k ""%~dp0RUN_MODULE_WINDOWS.bat" service-management-service"
start "CivicPulse Welfare Service 8084" cmd /k ""%~dp0RUN_MODULE_WINDOWS.bat" welfare-service"
start "CivicPulse Budget Service 8085" cmd /k ""%~dp0RUN_MODULE_WINDOWS.bat" budget-service"
start "CivicPulse Reporting Service 8087" cmd /k ""%~dp0RUN_MODULE_WINDOWS.bat" reporting-service"
start "CivicPulse API Gateway 8080" cmd /k ""%~dp0RUN_MODULE_WINDOWS.bat" api-gateway"
start "CivicPulse Frontend 5173" cmd /k ""%~dp0RUN_FRONTEND_WINDOWS.bat"

echo.
echo Startup commands were sent to separate terminal windows.
echo Frontend: http://localhost:5173
echo Analytics: select Reports in the left menu.
echo Reporting API: http://localhost:8087/api/reports/summary
echo PostgreSQL must already be running with the M1-M3 databases created.
echo.
pause
