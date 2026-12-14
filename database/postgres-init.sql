-- Runs once when the civicpulse-postgres Docker volume is first created.
-- Every service owns exactly one database; owners match the app user in docker-compose.m3.yml.
CREATE DATABASE civic_citizen_db OWNER civic_user;
CREATE DATABASE civic_grievance_db OWNER civic_user;
CREATE DATABASE civic_service_db OWNER civic_user;
CREATE DATABASE welfare_db OWNER civic_user;
CREATE DATABASE budget_db OWNER civic_user;
