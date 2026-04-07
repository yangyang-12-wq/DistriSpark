# 商品库存与秒杀系统 API 设计

## 1. 文档说明

本文档定义“商品库存与秒杀系统”第一阶段的 RESTful API 设计。接口设计遵循资源化、分层清晰、便于前后端联调的原则。文档重点覆盖课程作业要求中的核心业务接口。

统一说明：

1. 接口前缀统一以 `/api` 开头。
2. 请求与响应格式统一使用 `application/json`。
3. 需要登录的接口通过请求头 `Authorization: Bearer <token>` 传递身份信息。
4. 响应体采用统一结构，便于前端处理。

统一响应格式示例：

```json
{
  "code": 0,
  "message": "success",
  "data": {}
}
```

其中：

1. `code = 0` 表示成功。
2. 非 `0` 表示失败。
3. `message` 用于描述接口结果。
4. `data` 为具体业务数据。

## 2. 错误码约定

| 错误码 | 含义 | 说明 |
| --- | --- | --- |
| 0 | 成功 | 请求处理成功 |
| 1001 | 参数错误 | 请求参数缺失或格式不正确 |
| 1002 | 用户已存在 | 注册时手机号或用户名重复 |
| 1003 | 用户不存在 | 登录或查询时用户不存在 |
| 1004 | 密码错误 | 登录密码不匹配 |
| 1005 | 未登录或令牌无效 | 需要登录但 Token 缺失或失效 |
| 2001 | 商品不存在 | 指定商品 ID 无效 |
| 3001 | 库存不足 | 秒杀或扣减时库存不够 |
| 3002 | 秒杀活动未开始 | 未到秒杀开放时间 |
| 3003 | 秒杀活动已结束 | 已超过活动截止时间 |
| 3004 | 重复下单 | 同一用户重复参与同一商品秒杀 |
| 4001 | 订单不存在 | 查询订单时订单 ID 无效 |
| 5000 | 系统异常 | 服务内部异常 |

## 3. 用户服务 API

用户服务负责注册、登录和用户身份相关能力。

### 3.1 用户注册

- 路径：`/api/users/register`
- 方法：`POST`

请求参数：

| 参数名 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| username | string | 是 | 用户名 |
| password | string | 是 | 登录密码 |
| phone | string | 是 | 手机号 |

请求示例：

```json
{
  "username": "zhangsan",
  "password": "123456",
  "phone": "13800138000"
}
```

响应示例：

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "userId": 10001,
    "username": "zhangsan"
  }
}
```

错误码：

1. `1001` 参数错误
2. `1002` 用户已存在
3. `5000` 系统异常

### 3.2 用户登录

- 路径：`/api/users/login`
- 方法：`POST`

请求参数：

| 参数名 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| username | string | 是 | 用户名 |
| password | string | 是 | 登录密码 |

请求示例：

```json
{
  "username": "zhangsan",
  "password": "123456"
}
```

响应示例：

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "userId": 10001,
    "token": "eyJhbGciOiJIUzI1NiJ9.demo.token",
    "expireIn": 7200
  }
}
```

错误码：

1. `1001` 参数错误
2. `1003` 用户不存在
3. `1004` 密码错误
4. `5000` 系统异常

## 4. 商品服务 API

商品服务负责商品浏览与详情查询。

### 4.1 商品列表

- 路径：`/api/products`
- 方法：`GET`

请求参数：

| 参数名 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| page | int | 否 | 页码，默认 1 |
| size | int | 否 | 每页数量，默认 10 |
| keyword | string | 否 | 商品关键字搜索 |
| seckillOnly | boolean | 否 | 是否仅查看秒杀商品 |

响应示例：

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "page": 1,
    "size": 10,
    "total": 2,
    "records": [
      {
        "productId": 20001,
        "productName": "机械键盘",
        "price": 299.00,
        "seckillPrice": 199.00,
        "seckillStartTime": "2026-04-10 20:00:00",
        "seckillEndTime": "2026-04-10 21:00:00"
      },
      {
        "productId": 20002,
        "productName": "无线鼠标",
        "price": 99.00,
        "seckillPrice": 69.00,
        "seckillStartTime": "2026-04-10 20:00:00",
        "seckillEndTime": "2026-04-10 21:00:00"
      }
    ]
  }
}
```

错误码：

1. `1001` 参数错误
2. `5000` 系统异常

### 4.2 商品详情

- 路径：`/api/products/{productId}`
- 方法：`GET`

路径参数：

| 参数名 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| productId | long | 是 | 商品 ID |

响应示例：

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "productId": 20001,
    "productName": "机械键盘",
    "description": "适合办公与游戏场景的机械键盘",
    "price": 299.00,
    "seckillPrice": 199.00,
    "status": 1,
    "seckillStartTime": "2026-04-10 20:00:00",
    "seckillEndTime": "2026-04-10 21:00:00"
  }
}
```

错误码：

1. `2001` 商品不存在
2. `5000` 系统异常

## 5. 库存服务 API

库存服务负责库存查询和秒杀库存控制。

### 5.1 库存查询

- 路径：`/api/inventories/{productId}`
- 方法：`GET`

路径参数：

| 参数名 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| productId | long | 是 | 商品 ID |

响应示例：

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "productId": 20001,
    "availableStock": 120,
    "lockedStock": 5,
    "totalStock": 125
  }
}
```

错误码：

1. `2001` 商品不存在
2. `5000` 系统异常

### 5.2 秒杀库存预扣减说明

该接口通常不直接暴露给普通前端，而是由订单服务内部调用。其设计意义在于将秒杀库存控制集中放在库存服务中。

- 路径：`/api/inventories/seckill/deduct`
- 方法：`POST`

请求参数：

| 参数名 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| productId | long | 是 | 商品 ID |
| userId | long | 是 | 用户 ID |
| quantity | int | 是 | 购买数量，秒杀场景通常为 1 |
| activityId | long | 是 | 秒杀活动 ID |

请求示例：

```json
{
  "productId": 20001,
  "userId": 10001,
  "quantity": 1,
  "activityId": 30001
}
```

响应示例：

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "deducted": true,
    "remainStock": 119
  }
}
```

错误码：

1. `1001` 参数错误
2. `3001` 库存不足
3. `3002` 秒杀活动未开始
4. `3003` 秒杀活动已结束
5. `3004` 重复下单
6. `5000` 系统异常

## 6. 订单服务 API

订单服务负责下单与订单查询。

### 6.1 秒杀下单

- 路径：`/api/orders/seckill`
- 方法：`POST`

请求头：

| 参数名 | 是否必填 | 说明 |
| --- | --- | --- |
| Authorization | 是 | 登录令牌 |

请求参数：

| 参数名 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| productId | long | 是 | 商品 ID |
| activityId | long | 是 | 秒杀活动 ID |
| quantity | int | 是 | 购买数量，通常为 1 |

请求示例：

```json
{
  "productId": 20001,
  "activityId": 30001,
  "quantity": 1
}
```

响应示例：

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "orderId": 50001,
    "status": "PENDING",
    "message": "秒杀请求已受理"
  }
}
```

错误码：

1. `1001` 参数错误
2. `1005` 未登录或令牌无效
3. `2001` 商品不存在
4. `3001` 库存不足
5. `3002` 秒杀活动未开始
6. `3003` 秒杀活动已结束
7. `3004` 重复下单
8. `5000` 系统异常

### 6.2 订单查询

- 路径：`/api/orders/{orderId}`
- 方法：`GET`

请求头：

| 参数名 | 是否必填 | 说明 |
| --- | --- | --- |
| Authorization | 是 | 登录令牌 |

路径参数：

| 参数名 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| orderId | long | 是 | 订单 ID |

响应示例：

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "orderId": 50001,
    "userId": 10001,
    "productId": 20001,
    "productName": "机械键盘",
    "quantity": 1,
    "orderAmount": 199.00,
    "status": "SUCCESS",
    "createTime": "2026-04-10 20:00:02"
  }
}
```

错误码：

1. `1005` 未登录或令牌无效
2. `4001` 订单不存在
3. `5000` 系统异常

### 6.3 用户订单列表

- 路径：`/api/orders`
- 方法：`GET`

请求头：

| 参数名 | 是否必填 | 说明 |
| --- | --- | --- |
| Authorization | 是 | 登录令牌 |

请求参数：

| 参数名 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| page | int | 否 | 页码，默认 1 |
| size | int | 否 | 每页数量，默认 10 |
| status | string | 否 | 订单状态筛选 |

响应示例：

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "page": 1,
    "size": 10,
    "total": 1,
    "records": [
      {
        "orderId": 50001,
        "productId": 20001,
        "productName": "机械键盘",
        "quantity": 1,
        "orderAmount": 199.00,
        "status": "SUCCESS",
        "createTime": "2026-04-10 20:00:02"
      }
    ]
  }
}
```

错误码：

1. `1005` 未登录或令牌无效
2. `5000` 系统异常

## 7. 秒杀接口设计说明

### 7.1 为什么秒杀下单要单独设计接口

秒杀场景与普通下单不同，主要差异在于：

1. 并发量远高于普通下单。
2. 库存量有限，必须优先保证库存扣减原子性。
3. 需要限制重复下单。
4. 可能返回“排队中”而不是立即成功。

因此，系统单独提供 `/api/orders/seckill` 接口，使其在后续实现时可以接入限流、Redis 预扣减和异步队列等能力。

### 7.2 接口幂等性设计

为防止用户重复点击造成多次提交，秒杀下单接口应具备幂等处理能力。建议采用以下方式：

1. 前端请求携带唯一业务请求号。
2. 服务端根据 `userId + productId + activityId` 做幂等校验。
3. 数据库建立唯一索引，作为最终兜底。

## 8. 小结

本文档从用户服务、商品服务、库存服务、订单服务四个维度定义了核心 RESTful API，并重点说明了秒杀下单与库存扣减接口的设计思路。该接口设计便于后续课程阶段开展数据库建模、控制器开发和服务联调。
