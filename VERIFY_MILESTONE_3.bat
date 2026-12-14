@echo off
setlocal
set ROOT=%~dp0

echo [1/4] Running Welfare Service tests and build...
cd /d "%ROOT%welfare-service"
call mvn clean test
if errorlevel 1 goto failed

echo [2/4] Building Budget Service...
cd /d "%ROOT%budget-service"
call mvn clean package -DskipTests
if errorlevel 1 goto failed

echo [3/4] Building API Gateway...
cd /d "%ROOT%api-gateway"
call mvn clean package -DskipTests
if errorlevel 1 goto failed

echo [4/4] Building React frontend...
cd /d "%ROOT%frontend"
call npm install
if errorlevel 1 goto failed
call npm run build
if errorlevel 1 goto failed

echo.
echo All Milestone 3 build checks passed.
pause
exit /b 0

:failed
echo.
echo A build step failed. Read the error shown above and fix it before the demo.
pause
exit /b 1
