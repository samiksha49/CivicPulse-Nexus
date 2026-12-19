@echo off
setlocal
cd /d "%~dp0"
echo === Reporting Service tests and package ===
pushd reporting-service
call mvn test
if errorlevel 1 goto failed
popd

echo === Grievance Service package (Kafka producer integration) ===
pushd grievance-service
call mvn -DskipTests package
if errorlevel 1 goto failed
popd

echo === Service Management package (Kafka producer integration) ===
pushd service-management-service
call mvn -DskipTests package
if errorlevel 1 goto failed
popd

echo === API Gateway package (Reporting route) ===
pushd api-gateway
call mvn -DskipTests package
if errorlevel 1 goto failed
popd

echo === Frontend production build ===
pushd frontend
call npm install
if errorlevel 1 goto failed
call npm run build
if errorlevel 1 goto failed
popd

echo.
echo M4 verification commands completed successfully.
pause
exit /b 0

:failed
echo.
echo Verification failed. Read the error above and fix the reported module.
popd
pause
exit /b 1
