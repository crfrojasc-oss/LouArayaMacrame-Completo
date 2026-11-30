\c campannas_db

-- 1. Eliminacion de tablas en jerarquia inversa
DROP TABLE IF EXISTS collections;
DROP TABLE IF EXISTS marketing_schedule;
DROP TABLE IF EXISTS marketing_content;

-- 2. Creacion de tablas maestras y dependientes
CREATE TABLE marketing_content (
    content_id VARCHAR(64) PRIMARY KEY,
    content_type VARCHAR(12) NOT NULL,
    title VARCHAR(180) NOT NULL,
    subtitle TEXT NOT NULL,
    category VARCHAR(40) NOT NULL,
    CONSTRAINT chk_marketing_content_type CHECK (
        content_type IN ('CAMPAIGN', 'COLLECTION')
    )
);

CREATE INDEX idx_marketing_content_type ON marketing_content (content_type);
CREATE INDEX idx_marketing_content_category ON marketing_content (category);

CREATE TABLE marketing_schedule (
    content_id VARCHAR(64) PRIMARY KEY,
    start_date VARCHAR(40),
    end_date VARCHAR(40),
    is_active BOOLEAN,
    badge_text VARCHAR(100) NOT NULL,
    CONSTRAINT fk_marketing_schedule_content FOREIGN KEY (content_id)
        REFERENCES marketing_content(content_id) ON DELETE CASCADE,
    CONSTRAINT chk_marketing_schedule_null_group CHECK (
        (start_date IS NULL AND end_date IS NULL AND is_active IS NULL)
        OR
        (start_date IS NOT NULL AND end_date IS NOT NULL AND is_active IS NOT NULL)
    )
);

CREATE INDEX idx_marketing_schedule_is_active ON marketing_schedule (is_active);

CREATE TABLE collections (
    content_id VARCHAR(64) PRIMARY KEY,
    product_count INTEGER NOT NULL,
    CONSTRAINT fk_collections_content FOREIGN KEY (content_id)
        REFERENCES marketing_content(content_id) ON DELETE CASCADE,
    CONSTRAINT chk_collections_product_count CHECK (product_count >= 0)
);

-- 3. Insercion de datos semilla
INSERT INTO marketing_content (content_id, content_type, title, subtitle, category) VALUES
    ('camp_01', 'CAMPAIGN', 'Especial Bodas de Verano 2025', '15% de descuento en arcos matrimoniales a medida con paletas moradas y terracota.', 'Matrimonios'),
    ('camp_02', 'CAMPAIGN', 'Temporada Festivales & Escenarios', 'Arriendo y confección de backdrops gigantes para eventos y conciertos.', 'Festivales'),
    ('col_01', 'COLLECTION', 'Matrimonios & Bodas', 'Arcos ceremoniales, al altar y recuerdos tejidos', 'Matrimonios'),
    ('col_02', 'COLLECTION', 'Festivales & Eventos', 'Backdrops gigantes, iluminación y pérgolas', 'Festivales'),
    ('col_03', 'COLLECTION', 'Decoración de Interiores', 'Tapices de pared, lámparas y porta maceteros', 'Interiores');

INSERT INTO marketing_schedule (content_id, start_date, end_date, is_active, badge_text) VALUES
    ('camp_01', '01 Nov', '15 Dic', TRUE, 'Promoción Nupcial'),
    ('camp_02', '10 Nov', '30 Enero', TRUE, 'Alta Escena'),
    ('col_01', NULL, NULL, NULL, 'Nupcial Premium'),
    ('col_02', NULL, NULL, NULL, 'Alta Escena'),
    ('col_03', NULL, NULL, NULL, 'Hogar & Decoración');

INSERT INTO collections (content_id, product_count) VALUES
    ('col_01', 12),
    ('col_02', 18),
    ('col_03', 24);

-- 4. Comentarios SQL
COMMENT ON TABLE marketing_content IS 'Contenido promocional unificado (campannas y colecciones) del microservicio campannas. Al publicar una campanna con sendPush=true emite un evento para que notificaciones cree el aviso en notificaciones_db.';
COMMENT ON TABLE marketing_schedule IS 'Vigencia y etiqueta visual (badge) de campannas y colecciones; las colecciones mantienen vigencia nula.';
COMMENT ON TABLE collections IS 'Extension especifica para colecciones con el conteo de exhibicion de productos.';
