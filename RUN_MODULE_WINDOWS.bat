@echo off
cd /d "%~dp0%~1"
if errorlevel 1 (
  echo Could not find module folder: %~1
  pause
  exit /b 1
)
mvn spring-boot:run
