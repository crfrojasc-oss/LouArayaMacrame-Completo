\c eventos_db

-- 1. Eliminacion de tablas en jerarquia inversa
DROP TABLE IF EXISTS event_info;
DROP TABLE IF EXISTS event_schedule;
DROP TABLE IF EXISTS events;

-- 2. Creacion de tablas maestras y dependientes
CREATE TABLE events (
    event_id VARCHAR(64) PRIMARY KEY,
    title VARCHAR(180) NOT NULL,
    location_name VARCHAR(180) NOT NULL,
    address TEXT NOT NULL,
    city VARCHAR(80) NOT NULL
);

CREATE INDEX idx_events_city ON events (city);

CREATE TABLE event_schedule (
    event_id VARCHAR(64) PRIMARY KEY,
    coordinates POINT NOT NULL,
    start_date VARCHAR(40) NOT NULL,
    end_date VARCHAR(40) NOT NULL,
    schedule VARCHAR(80) NOT NULL,
    CONSTRAINT fk_event_schedule_event FOREIGN KEY (event_id)
        REFERENCES events(event_id) ON DELETE CASCADE
);

CREATE INDEX idx_event_schedule_start_date ON event_schedule (start_date);

CREATE TABLE event_info (
    event_id VARCHAR(64) PRIMARY KEY,
    stand_number VARCHAR(120) NOT NULL,
    description TEXT NOT NULL,
    status VARCHAR(20) NOT NULL,
    featured_collection VARCHAR(180) NOT NULL,
    CONSTRAINT fk_event_info_event FOREIGN KEY (event_id)
        REFERENCES events(event_id) ON DELETE CASCADE,
    CONSTRAINT chk_event_info_status CHECK (status IN ('En curso', 'Próximo'))
);

CREATE INDEX idx_event_info_status ON event_info (status);

-- 3. Insercion de datos semilla (POINT(longitude, latitude))
INSERT INTO events (event_id, title, location_name, address, city) VALUES
    ('evt_01', 'Feria Artesanal Parque Araucano', 'Parque Araucano', 'Av. Presidente Riesco 5330, Las Condes', 'Santiago'),
    ('evt_02', 'Showroom Nupcial Casona Las Condes', 'Casona Las Condes', 'Camino El Alba 12500, Las Condes', 'Santiago'),
    ('evt_03', 'Expo Bazar Diseño Valparaíso', 'Muelle Barón / Paseo 21 de Mayo', 'Paseo 21 de Mayo, Cerros de Valparaíso', 'Valparaíso'),
    ('evt_04', 'Feria de Artesanías de Viña del Mar', 'Plaza Vergara', 'Plaza Vergara S/N, Centro Viña', 'Viña del Mar'),
    ('evt_admin_01', 'Feria de Diseño & Macramé', 'Plaza de la Cultura', 'Av. Providencia 1200', 'Santiago');

INSERT INTO event_schedule (event_id, coordinates, start_date, end_date, schedule) VALUES
    ('evt_01', point(-70.5750, -33.4025), '15 Nov', '18 Nov', '11:00 - 20:30 hrs'),
    ('evt_02', point(-70.5120, -33.3850), '28 Nov', '30 Nov', '10:00 - 19:00 hrs'),
    ('evt_03', point(-71.6280, -33.0350), '05 Dic', '08 Dic', '12:00 - 21:00 hrs'),
    ('evt_04', point(-71.5518, -33.0245), '12 Dic', '15 Dic', '11:00 - 20:00 hrs'),
    ('evt_admin_01', point(-70.5700, -33.4000), 'Hoy', 'Fin de semana', '11:00 - 20:00 hrs');

INSERT INTO event_info (event_id, stand_number, description, status, featured_collection) VALUES
    ('evt_01', 'Stand #24 (Zona Textil & Deco)', 'Exhibición presencial con catálogo completo, muestras táctiles de algodón 100% natural y demostraciones de tejido de macramé en vivo.', 'En curso', 'Colección Decoración Boho & Hogar'),
    ('evt_02', 'Módulo A-08 (Alta Costura & Alta Decoración)', 'Espacio dedicado exclusivamente a arcos matrimoniales de macramé, caminos de mesa bordados a mano y recuerdos personalizados para eventos de bodas.', 'Próximo', 'Colección Nupcial & Bodas Premium'),
    ('evt_03', 'Stand #12 (Muelle Costero)', 'Encuentro de artesanía y diseño sustentable de la Quinta Región. Venta directa y toma de pedidos para la temporada estival.', 'Próximo', 'Colección Festivales & Accesorios'),
    ('evt_04', 'Stand #45', 'Edición especial navideña con promociones en lámparas colgantes, telares de pared y tapices artesanales.', 'Próximo', 'Colección Lámparas & Tapices'),
    ('evt_admin_01', 'Stand #15', 'Muestra artesanal de tejidos en macramé y colecciones a medida.', 'Próximo', 'Colección General');

-- 4. Comentarios SQL
COMMENT ON TABLE events IS 'Datos principales de ubicacion y titulo de ferias y showrooms del microservicio eventos.';
COMMENT ON TABLE event_schedule IS 'Coordenadas geograficas y etiquetas de fechas/horarios de cada evento.';
COMMENT ON COLUMN event_schedule.coordinates IS 'Tipo nativo POINT de PostgreSQL almacenado como (longitud, latitud).';
COMMENT ON TABLE event_info IS 'Detalle operativo, estado y coleccion destacada (texto libre) de cada evento.';
