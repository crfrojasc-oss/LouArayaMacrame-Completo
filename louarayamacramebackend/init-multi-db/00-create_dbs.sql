-- Script de creacion de bases de datos independientes para cada microservicio
-- Ejecutar conectado a una base existente (por ejemplo: psql -U postgres -d postgres -f 00-create_dbs.sql)

SELECT 'CREATE DATABASE usuarios_db' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'usuarios_db') \gexec
SELECT 'CREATE DATABASE solicitudes_db' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'solicitudes_db') \gexec
SELECT 'CREATE DATABASE notificaciones_db' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'notificaciones_db') \gexec
SELECT 'CREATE DATABASE eventos_db' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'eventos_db') \gexec
SELECT 'CREATE DATABASE catalogo_db' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'catalogo_db') \gexec
SELECT 'CREATE DATABASE campannas_db' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'campannas_db') \gexec
