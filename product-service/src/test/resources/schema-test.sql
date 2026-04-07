DROP TABLE IF EXISTS products;

CREATE TABLE products (
    product_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_name VARCHAR(128) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2) NOT NULL,
    seckill_price DECIMAL(10, 2),
    status TINYINT NOT NULL DEFAULT 1,
    activity_id BIGINT,
    seckill_start_time TIMESTAMP,
    seckill_end_time TIMESTAMP,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO products (
    product_id,
    product_name,
    description,
    price,
    seckill_price,
    status,
    activity_id,
    seckill_start_time,
    seckill_end_time
) VALUES
(1, '高并发读演示手机', '用于演示 Redis 缓存、Nginx 负载均衡与高并发商品详情读取。', 4999.00, 4599.00, 1, 10001, '2026-04-10 20:00:00', '2026-04-10 21:00:00'),
(2, '高并发读演示耳机', '用于演示静态页面访问与商品详情查询分离。', 899.00, 699.00, 1, 10002, '2026-04-10 20:00:00', '2026-04-10 21:00:00');
