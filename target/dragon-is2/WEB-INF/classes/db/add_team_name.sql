-- Run once if Create team fails with "column team_name does not exist"
-- Example: psql -h localhost -U your_user -d your_db -f src/main/resources/db/add_team_name.sql
ALTER TABLE persons ADD COLUMN IF NOT EXISTS team_name VARCHAR(255);
