# InstantGo

InstantGo 是一个基于 Spring Cloud 的即时零售与配送后端。项目覆盖登录、商品查询、异步下单、库存预扣、订单支付、商家接单、骑手抢单和超时取消。

## 技术栈

Java 17、Spring Boot 3、Spring Cloud Gateway、Nacos、OpenFeign、Spring Security、JWT、MyBatis-Plus、MySQL、Kafka、Redis、Redisson、Lua。

## 模块

| 模块 | 端口 | 职责 |
| --- | --- | --- |
| `instant-gateway` | 8080 | API 路由和 JWT 校验 |
| `instant-merchant` | 8081 | 商家接单与商品补货 |
| `instant-order` | 8082 | 登录、商品与订单接口、库存、Outbox 投递 |
| `instant-delivery` | 8083 | 配送任务创建、抢单与送达确认 |
| `instant-common` | — | 公共事件、状态枚举和响应模型 |

## 实现要点

- **Kafka 与 Outbox**。业务变更与事件共用一个 MySQL 事务，独立任务按事件类型投递 Kafka，支持租约、失败重试和补货消费去重。
- **Spring Cloud 与 OpenFeign**。Nacos 提供服务发现，网关统一转发请求。Feign 调用透传已认证的 JWT，下游服务校验角色和资源归属。
- **Redis 与 Redisson**。Lua 原子校验并预扣库存，Redisson 协调缓存重建和骑手抢单，订单超时取消后回补库存。

## 本地运行

1. 启动 MySQL、Redis、Kafka 和 Nacos。默认端口分别为 `3306`、`6379`、`9092` 和 `8848`。
2. 准备 MySQL 业务表，默认库名为 `instant_go_lab_v2`。执行[补货消费去重建表脚本](instant-order/src/main/resources/db/merchant-stock-consumption.sql)。
3. 设置 `MYSQL_PASSWORD` 和 `JWT_SECRET`。各服务使用同一个 `JWT_SECRET`，值是至少 32 字节随机数据的 Base64 编码。可用 `openssl rand -base64 32` 生成。
4. 使用 Java 17 和 Maven 构建项目，再启动 `OrderApplication`、`MerchantApplication`、`DeliveryApplication` 和 `GatewayApplication`。网关入口为 `http://localhost:8080`。

MySQL、Redis、Kafka 和 Nacos 的地址可通过各模块 `application.yml` 中的环境变量覆盖。
