-- Run the CREATE DATABASE statements as a PostgreSQL superuser only if these databases do not exist yet.
CREATE DATABASE welfare_db OWNER civic_user;
CREATE DATABASE budget_db OWNER civic_user;

-- Connect to each database separately and run the matching schema grant:
-- \c welfare_db
-- GRANT ALL ON SCHEMA public TO civic_user;
-- \c budget_db
-- GRANT ALL ON SCHEMA public TO civic_user;

-- Flyway applies each service's V1 migration automatically on first startup.
