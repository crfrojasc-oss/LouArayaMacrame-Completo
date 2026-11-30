\c catalogo_db

-- 1. Eliminacion de tablas en jerarquia inversa
DROP TABLE IF EXISTS product_assets;
DROP TABLE IF EXISTS product_specs;
DROP TABLE IF EXISTS products;

-- 2. Creacion de tablas maestras y dependientes
CREATE TABLE products (
    product_id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(180) NOT NULL,
    category VARCHAR(30) NOT NULL,
    price NUMERIC(12,2) NOT NULL,
    description TEXT NOT NULL,
    CONSTRAINT chk_products_category CHECK (
        category IN ('Matrimonios', 'Festivales', 'Interiores')
    ),
    CONSTRAINT chk_products_price CHECK (price >= 0)
);

CREATE INDEX idx_products_category ON products (category);

CREATE TABLE product_specs (
    product_id VARCHAR(64) PRIMARY KEY,
    dimensions TEXT NOT NULL,
    materials TEXT NOT NULL,
    is_available BOOLEAN NOT NULL DEFAULT TRUE,
    is_custom_order BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_product_specs_product FOREIGN KEY (product_id)
        REFERENCES products(product_id) ON DELETE CASCADE
);

CREATE INDEX idx_product_specs_is_available ON product_specs (is_available);

CREATE TABLE product_assets (
    product_id VARCHAR(64) PRIMARY KEY,
    qr_code_id VARCHAR(64) NOT NULL UNIQUE,
    image_resource_name VARCHAR(80),
    is_favorite BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_product_assets_product FOREIGN KEY (product_id)
        REFERENCES products(product_id) ON DELETE CASCADE
);

-- 3. Insercion de datos semilla
INSERT INTO products (product_id, name, category, price, description) VALUES
    ('prod_01', 'Arco Nupcial ''Brisa de Cobre''', 'Matrimonios', 180000.00, 'Estructura monumental tejida a mano en hilo de algodón de 5mm con detalles en madera nativa chilena y flecos largos.'),
    ('prod_02', 'Tapiz de Pared ''Bosque Nativo''', 'Interiores', 65000.00, 'Tapiz artesanal con diseño geométrico y tonos tierra, suspendido sobre una rama natural seleccionada de la cordillera.'),
    ('prod_03', 'Lámpara Colgante ''Sol del Sur''', 'Festivales', 48000.00, 'Lámpara de macramé con ondas envolventes que filtran la luz cálida proyectando patrones geométricos en las paredes.'),
    ('prod_04', 'Camino de Mesa ''Fiesta Silvestre''', 'Matrimonios', 35000.00, 'Camino de mesa calado ideal para banquetes y cenas rústicas chic, lavable y de alta firmeza.'),
    ('prod_05', 'Porta Macetero ''Triada Andina''', 'Interiores', 22000.00, 'Set triple de colgadores para plantas con cuentas de madera teñidas en tonos morados y terracota.'),
    ('prod_edge_0', 'Muestra de Borde', 'Interiores', 0.00, 'Pieza artesanal de macramé elaborada a mano.');

INSERT INTO product_specs (product_id, dimensions, materials, is_available, is_custom_order) VALUES
    ('prod_01', '220 cm alto x 180 cm ancho', 'Algodón 100% natural recuperado, argollas de madera de roble', TRUE, FALSE),
    ('prod_02', '110 cm alto x 80 cm ancho', 'Cordoncillo de algodón 4mm, varilla de avellano', TRUE, FALSE),
    ('prod_03', '70 cm largo x 40 cm diámetro', 'Estructura metálica inoxidable, cordel de algodón ecocertificado', TRUE, FALSE),
    ('prod_04', '200 cm largo x 35 cm ancho', 'Hilo de lino y algodón beige', TRUE, FALSE),
    ('prod_05', '120 cm largo', 'Hilo de algodón 3mm, argolla de madera', TRUE, FALSE),
    ('prod_edge_0', '1 cm x 1 cm', 'Hilo de algodón', FALSE, TRUE);

INSERT INTO product_assets (product_id, qr_code_id, image_resource_name, is_favorite) VALUES
    ('prod_01', 'QR-MAC-01', 'arco_nupcial', TRUE),
    ('prod_02', 'QR-MAC-02', 'tapiz_muro', FALSE),
    ('prod_03', 'QR-MAC-03', 'lampara_colgante', TRUE),
    ('prod_04', 'QR-MAC-04', 'camino_mesa', FALSE),
    ('prod_05', 'QR-MAC-05', 'porta_macetero', TRUE),
    ('prod_edge_0', 'QR-prod-edge-0', NULL, FALSE);

-- 4. Comentarios SQL
COMMENT ON TABLE products IS 'Catalogo maestro de piezas de macrame del microservicio catalogo.';
COMMENT ON TABLE product_specs IS 'Dimensiones, materiales y banderas de disponibilidad/pedido a medida (sin control de stock numerico).';
COMMENT ON TABLE product_assets IS 'Identificador unico de codigo QR, recurso visual drawable y estado global de favorito por producto.';
COMMENT ON COLUMN product_assets.is_favorite IS 'Propiedad global de favorito del producto en la app actual.';
