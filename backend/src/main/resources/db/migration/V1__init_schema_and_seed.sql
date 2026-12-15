CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    slug VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(160) NOT NULL,
    subtitle VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    size_label VARCHAR(60) NOT NULL,
    aspect_ratio DOUBLE PRECISION NOT NULL DEFAULT 1.0,
    magnet_type VARCHAR(40) NOT NULL,
    base_price NUMERIC(10, 2) NOT NULL,
    old_price NUMERIC(10, 2),
    extra_magnet_price NUMERIC(10, 2) NOT NULL DEFAULT 0,
    pack_sizes VARCHAR(60) NOT NULL,
    badge VARCHAR(60),
    featured BOOLEAN NOT NULL DEFAULT FALSE,
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE orders (
    id BIGSERIAL PRIMARY KEY,
    order_number VARCHAR(40) NOT NULL UNIQUE,
    customer_name VARCHAR(150) NOT NULL,
    customer_phone VARCHAR(50) NOT NULL,
    customer_email VARCHAR(150),
    delivery_method VARCHAR(30) NOT NULL,
    delivery_address TEXT,
    comment TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'NEW',
    total_amount NUMERIC(10, 2) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE order_items (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    product_id BIGINT REFERENCES products(id) ON DELETE SET NULL,
    product_name VARCHAR(160) NOT NULL,
    size_label VARCHAR(60) NOT NULL,
    pack_size INT NOT NULL,
    finish VARCHAR(20) NOT NULL DEFAULT 'GLOSSY',
    with_border BOOLEAN NOT NULL DEFAULT FALSE,
    quantity INT NOT NULL DEFAULT 1,
    unit_price NUMERIC(10, 2) NOT NULL,
    line_total NUMERIC(10, 2) NOT NULL
);

CREATE TABLE order_item_photos (
    id BIGSERIAL PRIMARY KEY,
    order_item_id BIGINT NOT NULL REFERENCES order_items(id) ON DELETE CASCADE,
    file_url VARCHAR(500) NOT NULL,
    original_filename VARCHAR(255),
    copies INT NOT NULL DEFAULT 1,
    sort_order INT NOT NULL DEFAULT 0
);

CREATE INDEX idx_orders_created_at ON orders(created_at DESC);
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_order_items_order_id ON order_items(order_id);
CREATE INDEX idx_order_item_photos_item_id ON order_item_photos(order_item_id);

INSERT INTO products (
    slug, name, subtitle, description, size_label, aspect_ratio, magnet_type,
    base_price, old_price, extra_magnet_price, pack_sizes, badge, featured, sort_order
) VALUES
(
    'square-5x5',
    'Квадратные фотомагниты 5×5 см',
    'Классический формат в стиле Instagram (2×2")',
    'Плотные акриловые магниты ручной прессовки с защитной ламинацией и мощным магнитным основанием. Идеально подходят для фотографий из путешествий, семейных моментов и подарков.',
    '5×5 см (2×2")',
    1.0,
    'ACRYLIC',
    790.00,
    990.00,
    110.00,
    '6,9,12,18',
    'Хит продаж',
    TRUE,
    1
),
(
    'classic-65x65',
    'Большие квадратные магниты 6.5×6.5 см',
    'Увеличенный формат с яркой фотопечатью (2.5×2.5")',
    'Крупные квадратные магниты премиум-класса. Больше деталей на каждом снимке, глубокая цветопередача на профессиональной фотобумаге и прочный металлический корпус.',
    '6.5×6.5 см (2.5×2.5")',
    1.0,
    'ACRYLIC',
    990.00,
    1290.00,
    140.00,
    '6,9,12,18',
    'Популярный',
    TRUE,
    2
),
(
    'portrait-65x9',
    'Прямоугольные магниты 6.5×9 см',
    'Портретный формат как полароид (2.5×3.5")',
    'Вытянутый формат для портретов, вертикальных снимков со смартфона и открыток. Отлично смотрится с белой рамкой в стиле Polaroid.',
    '6.5×9 см (2.5×3.5")',
    0.72,
    'ACRYLIC',
    1150.00,
    1390.00,
    160.00,
    '6,9,12',
    'Стиль Polaroid',
    TRUE,
    3
),
(
    'flexible-10x10',
    'Гибкие виниловые фотомагниты 10×10 см',
    'Лёгкие и тонкие магниты с полной магнитной основой',
    'Гибкий магнитный винил толщиной 0.7 мм с защитным покрытием от выцветания и влаги. Не бьются, легко крепятся даже на слегка изогнутые поверхности.',
    '10×10 см',
    1.0,
    'FLEXIBLE',
    890.00,
    1090.00,
    180.00,
    '4,6,8,12',
    'Скидка',
    FALSE,
    4
),
(
    'puzzle-9',
    'Магнит-пазл из вашего фото',
    'Одна фотография, разделённая на 9 магнитных фрагментов',
    'Загрузите любимый семейный или свадебный снимок — мы соберём из него эффектный магнитный пазл 15×15 см из 9 плотных квадратных магнитов.',
    '15×15 см (9 частей)',
    1.0,
    'PUZZLE',
    1290.00,
    1590.00,
    0.00,
    '1',
    'Оригинально',
    FALSE,
    5
),
(
    'gift-box-9',
    'Подарочный набор «Воспоминания»',
    '9 квадратных магнитов 5×5 см в крафтовой коробке с лентой',
    'Готовый подарок для близких: 9 фотомагнитов с вашими снимками, фирменная подарочная коробка с мягким ложементом и открытка для пожеланий.',
    '5×5 см + коробка',
    1.0,
    'GIFT_BOX',
    1490.00,
    1790.00,
    0.00,
    '9',
    'Идея подарка',
    TRUE,
    6
);
