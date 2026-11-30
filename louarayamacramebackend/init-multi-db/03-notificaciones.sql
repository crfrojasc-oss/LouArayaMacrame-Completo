\c notificaciones_db

-- 1. Eliminacion de tablas en jerarquia inversa
DROP TABLE IF EXISTS notification_delivery;
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS user_projection;

-- 2. Creacion de proyeccion local y tablas del microservicio
CREATE TABLE user_projection (
    user_id_string VARCHAR(64) PRIMARY KEY,
    email VARCHAR(254) NOT NULL UNIQUE,
    alias VARCHAR(50) NOT NULL
);

CREATE TABLE notifications (
    notification_id VARCHAR(64) PRIMARY KEY,
    title TEXT NOT NULL,
    message TEXT NOT NULL,
    notification_type VARCHAR(20) NOT NULL,
    target_route VARCHAR(40) NOT NULL,
    CONSTRAINT chk_notifications_type CHECK (
        notification_type IN ('Campaña', 'Solicitud', 'Feria', 'Novedad')
    ),
    CONSTRAINT chk_notifications_target_route CHECK (
        target_route IN ('catalog', 'map', 'request_history', 'dashboard')
    )
);

CREATE TABLE notification_delivery (
    notification_id VARCHAR(64) NOT NULL,
    user_id_string VARCHAR(64) NOT NULL,
    date_label VARCHAR(40) NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (notification_id, user_id_string),
    CONSTRAINT fk_notification_delivery_notification FOREIGN KEY (notification_id)
        REFERENCES notifications(notification_id) ON DELETE CASCADE,
    CONSTRAINT fk_notification_delivery_user_projection FOREIGN KEY (user_id_string)
        REFERENCES user_projection(user_id_string)
);

CREATE INDEX idx_notification_delivery_user_read ON notification_delivery (user_id_string, is_read);
CREATE INDEX idx_notification_delivery_user ON notification_delivery (user_id_string);

-- 3. Insercion de datos semilla
INSERT INTO user_projection (user_id_string, email, alias) VALUES
    ('admin_01', 'admin@louaraya.cl', 'lou_admin'),
    ('user_01', 'camila@mail.com', 'cami_silva'),
    ('user_02', 'matias@mail.com', 'mati_boho'),
    ('user_edge_01', 'luz.a@mail.com', 'luz_a');

INSERT INTO notifications (notification_id, title, message, notification_type, target_route) VALUES
    ('notif_01', '¡Nueva Colección Nupcial Morado & Cobre!', 'Descubre los nuevos arcos y caminos de mesa para bodas con detalles morados artesanales.', 'Campaña', 'catalog'),
    ('notif_02', 'Feria Artesanal Parque Araucano', 'Visítanos en el Stand #24 este fin de semana en Santiago.', 'Feria', 'map');

INSERT INTO notification_delivery (notification_id, user_id_string, date_label, is_read) VALUES
    ('notif_01', 'user_01', 'Hace 2 horas', FALSE),
    ('notif_02', 'user_01', 'Ayer', TRUE);

-- 4. Comentarios SQL
COMMENT ON TABLE user_projection IS 'Proyeccion local de usuarios_db.users (microservicio usuarios). Replica user_id_string, email y alias mediante el topico Kafka usuarios.eventos.';
COMMENT ON TABLE notifications IS 'Contenido de avisos del sistema. Consume eventos de campannas (cuando sendPush=true, prefijo emoji celebracion + titulo, subtitulo, tipo Campana, ruta catalog) y solicitudes (tipo Solicitud, ruta request_history).';
COMMENT ON TABLE notification_delivery IS 'Bandeja de entrega y estado de lectura por usuario destinatario en la app Android.';
