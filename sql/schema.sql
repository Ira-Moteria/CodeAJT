-- ============================================================
-- Freelance Finder – PostgreSQL Setup
-- Run this once in pgAdmin or psql before starting the app
-- ============================================================

-- Create the table in the default 'postgres' database (public schema)
CREATE TABLE IF NOT EXISTS usersAJT (
    id       SERIAL       PRIMARY KEY,
    name     VARCHAR(100) NOT NULL,
    email    VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);
