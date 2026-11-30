\c solicitudes_db

-- 1. Eliminacion de tablas en jerarquia inversa
DROP TABLE IF EXISTS request_progress;
DROP TABLE IF EXISTS request_specs;
DROP TABLE IF EXISTS requests;
DROP TABLE IF EXISTS user_projection;

-- 2. Creacion de proyeccion local y tablas del microservicio
CREATE TABLE user_projection (
    user_id_string VARCHAR(64) PRIMARY KEY,
    email VARCHAR(254) NOT NULL UNIQUE,
    alias VARCHAR(50) NOT NULL
);

CREATE TABLE requests (
    request_id VARCHAR(64) PRIMARY KEY,
    folio VARCHAR(32) NOT NULL UNIQUE,
    user_id_string VARCHAR(64) NOT NULL,
    user_alias VARCHAR(50) NOT NULL,
    estimated_price NUMERIC(12,2) NOT NULL DEFAULT 0,
    CONSTRAINT fk_requests_user_projection FOREIGN KEY (user_id_string)
        REFERENCES user_projection(user_id_string),
    CONSTRAINT chk_requests_estimated_price CHECK (estimated_price >= 0)
);

CREATE INDEX idx_requests_user_id_string ON requests (user_id_string);

CREATE TABLE request_specs (
    request_id VARCHAR(64) PRIMARY KEY,
    event_type VARCHAR(80) NOT NULL,
    dimensions TEXT NOT NULL,
    material_preference TEXT NOT NULL,
    color_palette TEXT NOT NULL,
    CONSTRAINT fk_request_specs_request FOREIGN KEY (request_id)
        REFERENCES requests(request_id) ON DELETE CASCADE,
    CONSTRAINT chk_request_specs_event_type CHECK (
        event_type IN ('Matrimonio', 'Festival', 'Hogar / Decoración', 'Otro')
    )
);

CREATE INDEX idx_request_specs_event_type ON request_specs (event_type);

CREATE TABLE request_progress (
    request_id VARCHAR(64) PRIMARY KEY,
    required_date VARCHAR(100) NOT NULL,
    comments TEXT NOT NULL DEFAULT '',
    status VARCHAR(20) NOT NULL,
    created_at VARCHAR(40) NOT NULL,
    CONSTRAINT fk_request_progress_request FOREIGN KEY (request_id)
        REFERENCES requests(request_id) ON DELETE CASCADE,
    CONSTRAINT chk_request_progress_status CHECK (
        status IN ('Pendiente', 'En Revisión', 'Aprobada', 'En Confección', 'Finalizada')
    )
);

CREATE INDEX idx_request_progress_status ON request_progress (status);

-- 3. Insercion de datos semilla
INSERT INTO user_projection (user_id_string, email, alias) VALUES
    ('admin_01', 'admin@louaraya.cl', 'lou_admin'),
    ('user_01', 'camila@mail.com', 'cami_silva'),
    ('user_02', 'matias@mail.com', 'mati_boho'),
    ('user_edge_01', 'luz.a@mail.com', 'luz_a');

INSERT INTO requests (request_id, folio, user_id_string, user_alias, estimated_price) VALUES
    ('req_101', 'COT-2024-001', 'user_01', 'cami_silva', 195000.00),
    ('req_102', 'COT-2024-002', 'user_02', 'mati_boho', 250000.00);

INSERT INTO request_specs (request_id, event_type, dimensions, material_preference, color_palette) VALUES
    ('req_101', 'Matrimonio', '240 cm alto x 200 cm ancho', 'Algodón 100% natural 5mm e hilo dorado', 'Crema, Terracota y Morado Suave'),
    ('req_102', 'Festival', '300 cm x 150 cm', 'Cordoncillo grueso de algodón ecológico', 'Natural y detalles violeta');

INSERT INTO request_progress (request_id, required_date, comments, status, created_at) VALUES
    ('req_101', '15 Diciembre 2024', 'Para altar principal al aire libre en casona de eventos.', 'En Revisión', '10 Nov 2024'),
    ('req_102', '20 Enero 2025', 'Backdrop para escenario secundario de música.', 'Pendiente', '12 Nov 2024');

-- 4. Comentarios SQL
COMMENT ON TABLE user_projection IS 'Proyeccion local de usuarios_db.users (microservicio usuarios). Replica user_id_string, email y alias mediante el topico Kafka usuarios.eventos.';
COMMENT ON TABLE requests IS 'Cabecera de solicitudes de pedidos personalizados de macrame. Al crear o actualizar una solicitud emite eventos asincronos para que notificaciones genere avisos con ruta request_history.';
COMMENT ON COLUMN requests.user_alias IS 'Snapshot del alias del cliente al momento de crear la solicitud.';
COMMENT ON TABLE request_specs IS 'Especificaciones tecnicas y esteticas de cada solicitud personalizada.';
COMMENT ON TABLE request_progress IS 'Seguimiento de estado, fecha requerida, comentarios y etiqueta temporal de creacion de la solicitud.';
