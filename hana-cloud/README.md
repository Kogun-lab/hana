# hana-cloud

Spring Cloud 版电商后端骨架。当前已经完成用户、商品、订单、后台四个核心服务的第一版迁移，并可通过网关统一访问。

## 模块

- `hana-common`: 公共返回体、常量、后续 DTO/异常/JWT 等公共能力
- `hana-gateway`: 统一网关，转发 `/api/user/**`、`/api/product/**`、`/api/order/**`、`/api/admin/**`
- `hana-user-service`: 登录、注册、用户资料查询
- `hana-product-service`: 商品列表、商品详情、品牌列表、商品上下架
- `hana-order-service`: 订单列表、订单详情、购物车概览
- `hana-admin-service`: 后台仪表盘、商品管理、订单管理、商品上下架

## 运行前提

- JDK 8
- Maven
- Nacos `localhost:8848`
- MySQL `localhost:3306/hana`

## 构建

```bash
./mvnw -f hana-cloud/pom.xml -DskipTests package
```

## 启动顺序

1. 启动 Nacos
2. 启动 `hana-user-service`
3. 启动 `hana-product-service`
4. 启动 `hana-order-service`
5. 启动 `hana-admin-service`
6. 启动 `hana-gateway`

## 各服务端口

- `hana-gateway`: `10010`
- `hana-user-service`: `10101`
- `hana-product-service`: `10102`
- `hana-order-service`: `10103`
- `hana-admin-service`: `10104`

## 通过网关访问

```bash
curl http://localhost:10010/api/user/health
curl http://localhost:10010/api/product/brands
curl "http://localhost:10010/api/product/list?pageNo=1&pageSize=5"
curl "http://localhost:10010/api/order/list?pageNo=1&pageSize=5"
curl http://localhost:10010/api/admin/dashboard
```

## 直接启动命令

```bash
./mvnw -f hana-cloud/pom.xml -pl hana-user-service spring-boot:run
./mvnw -f hana-cloud/pom.xml -pl hana-product-service spring-boot:run
./mvnw -f hana-cloud/pom.xml -pl hana-order-service spring-boot:run
./mvnw -f hana-cloud/pom.xml -pl hana-admin-service spring-boot:run
./mvnw -f hana-cloud/pom.xml -pl hana-gateway spring-boot:run
```

## 当前已迁移接口

### 用户服务

- `POST /api/user/login`
- `POST /api/user/register`
- `GET /api/user/profile?username=...`
- `GET /api/user/health`

### 商品服务

- `GET /api/product/health`
- `GET /api/product/brands`
- `GET /api/product/list`
- `GET /api/product/{id}`
- `POST /api/product/{id}/sale?isSale=1`

### 订单服务

- `GET /api/order/health`
- `GET /api/order/list`
- `GET /api/order/{id}`
- `GET /api/order/cart/overview?userId=...`

### 后台服务

- `GET /api/admin/health`
- `GET /api/admin/dashboard`
- `GET /api/admin/products`
- `GET /api/admin/orders`
- `POST /api/admin/products/{id}/sale?isSale=1`

## 后续建议

1. 把 `admin-service` 从直连数据库逐步改成通过 Feign 聚合 `product-service` 与 `order-service`
2. 在网关补统一鉴权过滤器，把用户 token 和后台 token 区分开
3. 增加 Redis、库存、下单写接口，再补前端联调
4. 最后再把旧的 `hana-fullstack` 逐步下线
