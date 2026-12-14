-- Run as PostgreSQL superuser in the postgres database.
-- Pass the role password without writing it into this file, for example:
--   psql -v app_password="your-password" -f database/setup.sql
CREATE USER civic_user WITH PASSWORD :'app_password';
CREATE DATABASE civic_citizen_db OWNER civic_user;
CREATE DATABASE civic_grievance_db OWNER civic_user;
GRANT ALL PRIVILEGES ON DATABASE civic_citizen_db TO civic_user;
GRANT ALL PRIVILEGES ON DATABASE civic_grievance_db TO civic_user;
