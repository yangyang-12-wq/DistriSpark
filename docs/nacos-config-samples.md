# Nacos Config Samples

在 Nacos 控制台 `http://localhost:8848/nacos` 中创建以下配置，Group 使用 `DEFAULT_GROUP`，格式选择 `YAML`。

## product-service.yml

```yaml
app:
  nacos:
    dynamic-message: product-message-from-nacos
  sentinel:
    product-detail-qps: 5
    product-list-qps: 10
```

验证动态配置：

```powershell
curl http://localhost:8080/api/products/config/nacos
```

修改 `app.nacos.dynamic-message` 后再次请求，应看到返回值变化。

## order-service.yml

```yaml
app:
  nacos:
    dynamic-message: order-message-from-nacos
  sentinel:
    submit-order-qps: 3
```

验证动态配置：

```powershell
curl http://localhost:8080/api/orders/config/nacos
```

## gateway-service.yml

```yaml
app:
  gateway:
    flow:
      product-count: 20
      order-count: 10
```

网关路由使用 Nacos 注册中心的服务名：

```powershell
curl http://localhost:8080/api/products/1
curl http://localhost:8080/api/products/stats/instance
```

启动两个 `product-service` 实例后，多次请求 `/api/products/stats/instance`，返回的 `instanceId` 应在 `product-service-1` 和 `product-service-2` 之间变化。
