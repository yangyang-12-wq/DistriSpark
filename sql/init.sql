CREATE DATABASE IF NOT EXISTS flash_sale_system
DEFAULT CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS inventory_db
DEFAULT CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS order_db
DEFAULT CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS payment_db
DEFAULT CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE flash_sale_system;

DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(64) NOT NULL,
    password VARCHAR(128) NOT NULL,
    nickname VARCHAR(64) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_users_username (username)
);

CREATE TABLE products (
    product_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_name VARCHAR(128) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2) NOT NULL,
    seckill_price DECIMAL(10, 2),
    status TINYINT NOT NULL DEFAULT 1,
    activity_id BIGINT,
    seckill_start_time DATETIME,
    seckill_end_time DATETIME,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_products_status (status),
    KEY idx_products_activity_time (activity_id, seckill_start_time, seckill_end_time)
);

INSERT INTO users (username, password, nickname) VALUES
('demo_user_1', '$2a$10$7g0j4NfD8hF6lJ1UqMgj8.yqMCA0nVddOcxXS6jttuPAHyBs64K6K', 'DemoUser1'),
('demo_user_2', '$2a$10$7g0j4NfD8hF6lJ1UqMgj8.yqMCA0nVddOcxXS6jttuPAHyBs64K6K', 'DemoUser2'),
('demo_user_3', '$2a$10$7g0j4NfD8hF6lJ1UqMgj8.yqMCA0nVddOcxXS6jttuPAHyBs64K6K', 'DemoUser3');

INSERT INTO products (
    product_name,
    description,
    price,
    seckill_price,
    status,
    activity_id,
    seckill_start_time,
    seckill_end_time
) VALUES
('Flash Sale Phone', 'Demo product for distributed transaction seckill flow.', 4999.00, 4599.00, 1, 10001, '2024-01-01 00:00:00', '2030-01-01 00:00:00'),
('Flash Sale Headset', 'Demo product for inventory reservation and payment flow.', 899.00, 699.00, 1, 10002, '2024-01-01 00:00:00', '2030-01-01 00:00:00'),
('Flash Sale Router', 'Demo product for retry and compensation verification.', 399.00, 299.00, 1, 10003, '2024-01-01 00:00:00', '2030-01-01 00:00:00');

USE inventory_db;

DROP TABLE IF EXISTS stock_reservations;
DROP TABLE IF EXISTS inventories;

CREATE TABLE inventories (
    inventory_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id BIGINT NOT NULL,
    total_stock INT NOT NULL DEFAULT 0,
    available_stock INT NOT NULL DEFAULT 0,
    locked_stock INT NOT NULL DEFAULT 0,
    version INT NOT NULL DEFAULT 0,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_inventories_product_id (product_id),
    KEY idx_inventories_available_stock (available_stock)
);

CREATE TABLE stock_reservations (
    reservation_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    activity_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    reservation_status VARCHAR(32) NOT NULL,
    event_status VARCHAR(32) NOT NULL DEFAULT 'NONE',
    failure_reason VARCHAR(128),
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_stock_reservations_order_id (order_id),
    KEY idx_stock_reservations_product_id (product_id),
    KEY idx_stock_reservations_event_status (event_status)
);

INSERT INTO inventories (product_id, total_stock, available_stock, locked_stock, version) VALUES
(1, 1000, 1000, 0, 0),
(2, 800, 800, 0, 0),
(3, 600, 600, 0, 0);

USE order_db;

DROP TABLE IF EXISTS orders;

CREATE TABLE orders (
    order_id BIGINT PRIMARY KEY,
    order_no VARCHAR(64) NOT NULL,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    activity_id BIGINT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    order_amount DECIMAL(10, 2) NOT NULL,
    order_status VARCHAR(32) NOT NULL,
    status_reason VARCHAR(128),
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_orders_order_no (order_no),
    UNIQUE KEY uk_orders_user_product_activity (user_id, product_id, activity_id),
    KEY idx_orders_user_id (user_id),
    KEY idx_orders_product_id (product_id)
);

USE payment_db;

DROP TABLE IF EXISTS payments;

CREATE TABLE payments (
    payment_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    payment_no VARCHAR(64) NOT NULL,
    order_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    payment_amount DECIMAL(10, 2) NOT NULL,
    payment_status VARCHAR(32) NOT NULL,
    notify_status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    retry_count INT NOT NULL DEFAULT 0,
    last_error VARCHAR(255),
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_payments_order_id (order_id),
    UNIQUE KEY uk_payments_payment_no (payment_no),
    KEY idx_payments_notify_status (notify_status)
);
