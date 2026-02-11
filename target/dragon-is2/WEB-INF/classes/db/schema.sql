-- Tables for Dragon IS (PostgreSQL). Run once if JPA schema-generation didn't create them.
-- Example: psql -h localhost -U dragon_user -d studs -f src/main/resources/db/schema.sql

CREATE TABLE IF NOT EXISTS dragon_caves (
    id BIGSERIAL PRIMARY KEY,
    depth DOUBLE PRECISION NOT NULL,
    number_of_treasures INTEGER NOT NULL CHECK (number_of_treasures > 0)
);

CREATE TABLE IF NOT EXISTS dragon_heads (
    id BIGSERIAL PRIMARY KEY,
    size DOUBLE PRECISION NOT NULL,
    eyes_count BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS persons (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    eye_color VARCHAR(50),
    hair_color VARCHAR(50) NOT NULL,
    x INTEGER NOT NULL,
    y INTEGER NOT NULL,
    z REAL NOT NULL,
    height DOUBLE PRECISION CHECK (height IS NULL OR height > 0),
    weight REAL NOT NULL CHECK (weight > 0),
    passport_id VARCHAR(255) UNIQUE CHECK (passport_id IS NULL OR length(passport_id) >= 8),
    team_name VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS dragons (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    x REAL NOT NULL,
    y INTEGER NOT NULL,
    creation_date TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    cave_id BIGINT NOT NULL REFERENCES dragon_caves(id),
    killer_id BIGINT REFERENCES persons(id),
    age INTEGER NOT NULL CHECK (age > 0),
    color VARCHAR(50),
    type VARCHAR(50),
    character VARCHAR(50) NOT NULL,
    head_id BIGINT REFERENCES dragon_heads(id)
);

CREATE INDEX IF NOT EXISTS idx_dragons_cave_id ON dragons(cave_id);
CREATE INDEX IF NOT EXISTS idx_dragons_killer_id ON dragons(killer_id);
CREATE INDEX IF NOT EXISTS idx_dragons_head_id ON dragons(head_id);

CREATE TABLE IF NOT EXISTS import_operations (
    id BIGSERIAL PRIMARY KEY,
    status VARCHAR(20) NOT NULL,
    user_id VARCHAR(255),
    added_count INTEGER,
    started_at TIMESTAMP WITH TIME ZONE NOT NULL,
    finished_at TIMESTAMP WITH TIME ZONE,
    error_message VARCHAR(2000)
);
