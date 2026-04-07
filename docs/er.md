# 商品库存与秒杀系统数据库 ER 设计

## 1. 文档说明

本文档用于描述“商品库存与秒杀系统”的数据库实体关系设计。设计目标是在满足课程作业功能要求的基础上，尽量体现秒杀场景下的数据组织方式、主外键关系和索引设计思路。

## 2. 实体说明

本系统至少包含以下四个核心实体：

1. 用户表 `user`
2. 商品表 `product`
3. 库存表 `inventory`
4. 订单表 `orders`

其中：

1. 用户表用于存储注册用户基本信息。
2. 商品表用于存储商品展示与秒杀活动信息。
3. 库存表用于管理商品库存数量和版本控制字段。
4. 订单表用于记录用户下单结果与订单状态。

## 3. ER 图

```mermaid
erDiagram
    USER ||--o{ ORDERS : places
    PRODUCT ||--|| INVENTORY : owns
    PRODUCT ||--o{ ORDERS : contains

    USER {
        BIGINT user_id PK
        VARCHAR username
        VARCHAR password_hash
        VARCHAR phone
        TINYINT status
        DATETIME create_time
        DATETIME update_time
    }

    PRODUCT {
        BIGINT product_id PK
        VARCHAR product_name
        TEXT description
        DECIMAL price
        DECIMAL seckill_price
        TINYINT status
        BIGINT activity_id
        DATETIME seckill_start_time
        DATETIME seckill_end_time
        DATETIME create_time
        DATETIME update_time
    }

    INVENTORY {
        BIGINT inventory_id PK
        BIGINT product_id FK
        INT total_stock
        INT available_stock
        INT locked_stock
        INT version
        DATETIME update_time
    }

    ORDERS {
        BIGINT order_id PK
        BIGINT user_id FK
        BIGINT product_id FK
        BIGINT activity_id
        INT quantity
        DECIMAL order_amount
        VARCHAR order_status
        VARCHAR order_no
        DATETIME create_time
        DATETIME update_time
    }
```

## 4. 数据表设计

### 4.1 用户表 `user`

| 字段名 | 类型 | 主键/外键 | 是否为空 | 说明 |
| --- | --- | --- | --- | --- |
| user_id | bigint | 主键 | 否 | 用户 ID |
| username | varchar(64) | 唯一 | 否 | 用户名 |
| password_hash | varchar(128) | 否 | 否 | 加密后的密码摘要 |
| phone | varchar(20) | 唯一 | 否 | 手机号 |
| status | tinyint | 否 | 否 | 用户状态，1 表示正常，0 表示禁用 |
| create_time | datetime | 否 | 否 | 创建时间 |
| update_time | datetime | 否 | 否 | 更新时间 |

索引建议：

1. 主键索引：`user_id`
2. 唯一索引：`username`
3. 唯一索引：`phone`

设计说明：

1. 用户名和手机号均应保证唯一，避免重复注册。
2. 密码采用摘要存储，不保存明文密码。

### 4.2 商品表 `product`

| 字段名 | 类型 | 主键/外键 | 是否为空 | 说明 |
| --- | --- | --- | --- | --- |
| product_id | bigint | 主键 | 否 | 商品 ID |
| product_name | varchar(128) | 否 | 否 | 商品名称 |
| description | text | 否 | 是 | 商品描述 |
| price | decimal(10,2) | 否 | 否 | 原价 |
| seckill_price | decimal(10,2) | 否 | 是 | 秒杀价 |
| status | tinyint | 否 | 否 | 商品状态，1 上架，0 下架 |
| activity_id | bigint | 否 | 是 | 秒杀活动 ID |
| seckill_start_time | datetime | 否 | 是 | 秒杀开始时间 |
| seckill_end_time | datetime | 否 | 是 | 秒杀结束时间 |
| create_time | datetime | 否 | 否 | 创建时间 |
| update_time | datetime | 否 | 否 | 更新时间 |

索引建议：

1. 主键索引：`product_id`
2. 普通索引：`status`
3. 联合索引：`activity_id, seckill_start_time, seckill_end_time`

设计说明：

1. 商品基础信息与秒杀活动信息可先放在同一张表，便于课程作业实现。
2. 如果后续系统继续扩展，可拆分为商品表与活动表。

### 4.3 库存表 `inventory`

| 字段名 | 类型 | 主键/外键 | 是否为空 | 说明 |
| --- | --- | --- | --- | --- |
| inventory_id | bigint | 主键 | 否 | 库存记录 ID |
| product_id | bigint | 外键 | 否 | 关联商品 ID |
| total_stock | int | 否 | 否 | 总库存 |
| available_stock | int | 否 | 否 | 可用库存 |
| locked_stock | int | 否 | 否 | 锁定库存 |
| version | int | 否 | 否 | 乐观锁版本号 |
| update_time | datetime | 否 | 否 | 更新时间 |

索引建议：

1. 主键索引：`inventory_id`
2. 唯一索引：`product_id`
3. 普通索引：`available_stock`

设计说明：

1. `available_stock` 表示当前可售库存。
2. `locked_stock` 表示已下单但尚未完成最终确认的库存。
3. `version` 用于乐观锁控制，减少并发更新冲突。

### 4.4 订单表 `orders`

| 字段名 | 类型 | 主键/外键 | 是否为空 | 说明 |
| --- | --- | --- | --- | --- |
| order_id | bigint | 主键 | 否 | 订单 ID |
| order_no | varchar(64) | 唯一 | 否 | 订单编号 |
| user_id | bigint | 外键 | 否 | 下单用户 ID |
| product_id | bigint | 外键 | 否 | 商品 ID |
| activity_id | bigint | 否 | 是 | 秒杀活动 ID |
| quantity | int | 否 | 否 | 购买数量 |
| order_amount | decimal(10,2) | 否 | 否 | 订单金额 |
| order_status | varchar(32) | 否 | 否 | 订单状态，如 PENDING、SUCCESS、CANCELLED |
| create_time | datetime | 否 | 否 | 创建时间 |
| update_time | datetime | 否 | 否 | 更新时间 |

索引建议：

1. 主键索引：`order_id`
2. 唯一索引：`order_no`
3. 普通索引：`user_id`
4. 普通索引：`product_id`
5. 联合唯一索引：`user_id, product_id, activity_id`

设计说明：

1. 联合唯一索引可用于限制同一用户在同一秒杀活动中重复下单。
2. `order_status` 支持记录秒杀处理中间状态，适合后续异步化设计。

## 5. 实体关系说明

### 5.1 用户与订单

一个用户可以产生多条订单记录，因此 `USER` 与 `ORDERS` 是一对多关系。

### 5.2 商品与库存

一个商品对应一条库存记录，因此 `PRODUCT` 与 `INVENTORY` 是一对一关系。

### 5.3 商品与订单

一个商品可以出现在多条订单中，因此 `PRODUCT` 与 `ORDERS` 是一对多关系。

## 6. 秒杀场景下的数据设计说明

### 6.1 为什么库存单独建表

库存是高并发竞争最激烈的数据，单独建表有以下好处：

1. 商品信息与库存信息分离，避免频繁更新商品表。
2. 库存表可以针对并发扣减做专门优化。
3. 有利于后续扩展 Redis 缓存、分库分表和异步扣减。

### 6.2 为什么订单需要状态字段

秒杀场景中，用户提交请求后不一定立即完成支付或最终确认，因此订单状态至少应支持：

1. `PENDING`，表示已受理但仍在处理中。
2. `SUCCESS`，表示下单成功。
3. `CANCELLED`，表示超时取消或业务失败。

### 6.3 为什么要有乐观锁字段

库存扣减是典型并发写场景。引入 `version` 字段后，可以配合更新语句实现乐观锁控制，例如：

```sql
update inventory
set available_stock = available_stock - 1,
    version = version + 1
where product_id = ?
  and available_stock > 0
  and version = ?;
```

这种方式可以减少并发更新时的数据覆盖问题，是秒杀系统中常见的数据库层保护手段。

## 7. 小结

本 ER 设计围绕用户、商品、库存、订单四个核心实体展开，既满足基础电商业务需求，也体现了秒杀系统对于高并发库存控制、防重复下单和订单状态管理的设计要求，为下一阶段数据库建表和后端实现提供了直接参考。
