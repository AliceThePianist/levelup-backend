-- Ejecutar manualmente con psql como operador de PostgreSQL en el servidor.
-- Después, asignar la contraseña con: \password levelup_user
\set ON_ERROR_STOP on

SELECT 'CREATE ROLE levelup_user LOGIN'
WHERE NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'levelup_user')
\gexec

SELECT 'CREATE DATABASE levelup_db OWNER levelup_user'
WHERE NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = 'levelup_db')
\gexec

GRANT CONNECT ON DATABASE levelup_db TO levelup_user;
\connect levelup_db
GRANT USAGE, CREATE ON SCHEMA public TO levelup_user;
