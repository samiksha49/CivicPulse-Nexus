-- Run as a PostgreSQL superuser in the postgres database.
-- If the database already exists, skip the CREATE DATABASE statement.
CREATE DATABASE civic_service_db OWNER civic_user;
GRANT ALL PRIVILEGES ON DATABASE civic_service_db TO civic_user;
