docker exec -i postgres-db psql -U postgres -d postgres < 00-create_dbs.sql
docker exec -i postgres-db psql -U postgres -d postgres < 01-usuarios.sql
docker exec -i postgres-db psql -U postgres -d postgres < 02-solicitudes.sql
docker exec -i postgres-db psql -U postgres -d postgres < 03-notificaciones.sql
docker exec -i postgres-db psql -U postgres -d postgres < 04-eventos.sql
docker exec -i postgres-db psql -U postgres -d postgres < 05-catalogo.sql
docker exec -i postgres-db psql -U postgres -d postgres < 06-campannas.sql