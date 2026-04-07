# flash-sale-system

Minimal multi-module Spring Boot flash-sale system for coursework verification.

## Modules

- `product-service`: product query service and cache demo
- `inventory-service`: Redis seckill pre-deduction, purchase limit, stock reservation, stock confirmation
- `order-service`: order creation, stock result consumption, payment result consumption
- `payment-service`: simulated payment acceptance, payment result event publishing
- `common`: shared DTOs and MQ payloads

## Databases

`sql/init.sql` creates and initializes:

- `flash_sale_system`
- `inventory_db`
- `order_db`
- `payment_db`

## Core Consistency Design

1. `order-service` loads product data from `product-service`.
2. `order-service` calls `inventory-service` reserve API.
3. `inventory-service` uses Redis Lua to prevent overselling and enforce per-user purchase limits.
4. `order-service` writes a pending order and sends `stock-confirm-topic`.
5. `inventory-service` confirms DB stock and publishes `stock-result-topic`.
6. `order-service` consumes the stock result and updates the order to `CREATED` or `FAILED`.
7. `order-service` calls `payment-service` to accept payment.
8. `payment-service` stores payment state and publishes `payment-result-topic`.
9. `order-service` consumes the payment result and updates the order to `PAID` or `PAY_FAILED`.

Failure handling:

- `inventory-service` uses Kafka retry + DLT on stock confirmation.
- `payment-service` retries unsent payment result events from DB.
- order and payment updates are idempotent by status transition rules and unique keys.

## Build

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd clean package -DskipTests
```

## Local Run

1. Start infrastructure:

```powershell
docker compose up -d mysql redis zookeeper kafka
```

2. Start services:

```powershell
.\mvnw.cmd -pl product-service spring-boot:run
.\mvnw.cmd -pl inventory-service spring-boot:run
.\mvnw.cmd -pl payment-service spring-boot:run
.\mvnw.cmd -pl order-service spring-boot:run
```

Or run everything with Docker:

```powershell
docker compose up --build -d
```

## Key APIs

Product:

- `GET /api/products/1`

Inventory:

- `GET /api/inventories/1`
- `GET /api/inventories/reservations/{orderId}`

Order:

- `POST /api/orders/seckill`
- `GET /api/orders/{orderId}`
- `GET /api/orders?userId=1`
- `POST /api/orders/{orderId}/pay`

Payment:

- `POST /api/payments`
- `GET /api/payments/orders/{orderId}`

## Verification Steps

### 1. Seckill submit

```http
POST /api/orders/seckill
Content-Type: application/json

{
  "userId": 1,
  "productId": 1
}
```

Expected:

- response status is `PENDING_STOCK`
- order row is created in `order_db.orders`
- stock reservation row is created in `inventory_db.stock_reservations`
- final order status becomes `CREATED`

### 2. Purchase limit

Submit the same request twice for the same user and product.

Expected:

- second request is rejected
- Redis limit key prevents repeated successful reservation
- DB unique key still protects the order table

### 3. Payment success

```http
POST /api/orders/{orderId}/pay
Content-Type: application/json

{
  "userId": 1,
  "simulateSuccess": true
}
```

Expected:

- payment row is written to `payment_db.payments`
- payment result event is published
- order status becomes `PAID`

### 4. Payment failure

```http
POST /api/orders/{orderId}/pay
Content-Type: application/json

{
  "userId": 1,
  "simulateSuccess": false
}
```

Expected:

- payment row status becomes `FAILED`
- order status becomes `PAY_FAILED`

### 5. Retry / compensation

- stop Kafka or force producer failure to observe pending payment notifications
- restart the failing dependency
- verify `payment-service` scheduled retry sends the event successfully
- for stock confirmation failures, inspect Kafka DLT handling and confirm order status becomes `FAILED`
