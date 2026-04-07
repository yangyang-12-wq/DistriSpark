# 高并发读演示说明

## 1. 演示目标

本演示围绕“商品详情高并发读”展开，重点体现以下能力：

1. 两个后端实例同时提供商品详情查询服务
2. Nginx 对动态接口做负载均衡，对静态资源直接返回
3. Redis 缓存商品详情，降低数据库读压力
4. 通过压测观察响应时间，并验证多个实例分担请求是否接近均衡

## 2. 容器启动

默认使用轮询负载均衡：

```bash
docker compose up --build -d
```

切换为 `least_conn`：

```bash
NGINX_LB_POLICY=least_conn docker compose up --build -d
```

PowerShell 写法：

```powershell
$env:NGINX_LB_POLICY='least_conn'
docker compose up --build -d
```

当前容器端口规划如下：

1. Nginx：`80`
2. 商品服务实例 1：`8081`
3. 商品服务实例 2：`8082`
4. MySQL：宿主机 `3307` 映射容器 `3306`
5. Redis：`6379`

访问地址：

1. 前端页面：`http://localhost`
2. 动态接口：`http://localhost/api/products/1`
3. 实例 1 直连：`http://localhost:8081/api/products/1`
4. 实例 2 直连：`http://localhost:8082/api/products/1`

## 3. 负载均衡算法

当前保留两套 Nginx 配置：

1. `nginx/conf/round_robin.conf`
   说明：默认轮询，适合请求耗时差异不大时平均分配流量
2. `nginx/conf/least_conn.conf`
   说明：优先把请求转发给当前连接数更少的实例，适合请求处理耗时波动较大的场景

切换方式通过环境变量 `NGINX_LB_POLICY` 控制。

## 4. 动静分离设计

### 4.1 静态资源

以下资源由 Nginx 直接返回，不进入 Spring Boot：

1. `/index.html`
2. `/styles.css`
3. `/app.js`

### 4.2 动态接口

以下请求由 Nginx 转发到后端实例：

1. `/api/products`
2. `/api/products/{id}`
3. `/instance-1/api/products/stats/instance`
4. `/instance-2/api/products/stats/instance`

## 5. 压测步骤

### 5.1 动态接口压测

压测目标：

`GET http://localhost/api/products/1`

JMeter 建议配置：

1. Thread Group：`200` 线程
2. Ramp-Up：`10` 秒
3. Loop Count：`100`
4. HTTP Request Method：`GET`
5. Path：`/api/products/1`

重点观察指标：

1. `Average`
2. `95% Line`
3. `Throughput`
4. `Error %`

### 5.2 静态资源压测

压测目标：

1. `GET http://localhost/index.html`
2. `GET http://localhost/styles.css`
3. `GET http://localhost/app.js`

建议将静态资源压测和动态接口压测分开进行，便于对比：

1. 静态资源由 Nginx 直接返回，通常响应更快
2. 动态接口需要经过 Nginx、Spring Boot、Redis、MySQL

## 6. 如何验证负载均衡生效

### 6.1 观察返回体中的实例标识

请求：

`http://localhost/api/products/1`

返回 JSON 中包含：

1. `servedBy`
2. `fromCache`

连续多次请求后，如果 `servedBy` 在 `product-service-1` 和 `product-service-2` 之间切换，说明 Nginx 已将流量分发到不同实例。

### 6.2 观察实例统计接口

压测结束后分别访问：

1. `http://localhost/instance-1/api/products/stats/instance`
2. `http://localhost/instance-2/api/products/stats/instance`

重点观察字段：

1. `productDetailRequestCount`
2. `productListRequestCount`

在轮询或最少连接模式下，`productDetailRequestCount` 应大致接近，不要求完全相同，但不应长期严重倾斜。

### 6.3 观察响应头

动态请求响应头中包含：

1. `X-Lb-Policy`
2. `X-Upstream-Addr`

其中：

1. `X-Lb-Policy` 用于确认当前负载均衡算法
2. `X-Upstream-Addr` 用于确认本次请求被转发到哪个后端实例

## 7. 缓存方案说明

### 7.1 缓存对象

缓存键：

`product:detail:{productId}`

缓存内容为商品详情 JSON。

### 7.2 缓存穿透

策略：

1. 商品不存在时写入空值占位
2. 空值使用较短 TTL
3. 避免同一个不存在的商品反复打到数据库

### 7.3 缓存击穿

策略：

1. 热点商品缓存回源时加 Redis 分布式锁
2. 同一时刻仅允许一个请求重建缓存
3. 其他请求短暂等待后重试读取缓存

### 7.4 缓存雪崩

策略：

1. 商品缓存采用“基础 TTL + 随机抖动”
2. 避免大量 key 在同一时间集中失效

### 7.5 Redis 不可用降级

策略：

1. 读缓存失败时回退到数据库查询
2. 保证 Redis 故障时接口仍可继续提供查询能力

## 8. 推荐演示顺序

1. 启动容器并打开首页
2. 首次访问商品详情，观察 `fromCache=false`
3. 再次访问同一商品，观察 `fromCache=true`
4. 连续多次访问 `/api/products/1`，观察 `servedBy` 在两个实例间切换
5. 压测 `/api/products/1`
6. 查看两个实例统计接口，确认请求数量接近
7. 切换为 `least_conn` 后重复以上步骤
