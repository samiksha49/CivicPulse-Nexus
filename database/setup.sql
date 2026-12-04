-- Run as PostgreSQL superuser in the postgres database.
CREATE USER civic_user WITH PASSWORD 'civic_pass';
CREATE DATABASE civic_citizen_db OWNER civic_user;
CREATE DATABASE civic_grievance_db OWNER civic_user;
GRANT ALL PRIVILEGES ON DATABASE civic_citizen_db TO civic_user;
GRANT ALL PRIVILEGES ON DATABASE civic_grievance_db TO civic_user;
