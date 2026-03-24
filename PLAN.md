# Hana 项目整体推进计划

> 目标：面试可讲、可演示、有技术深度的完整项目组合
> 更新时间：2025-03

---

## 一、项目全景

```
hana/
├── hana-cloud/        Spring Cloud 电商微服务（业务系统）
│   ├── hana-gateway
│   ├── hana-user-service
│   ├── hana-product-service
│   ├── hana-order-service
│   └── hana-admin-service
├── hana-platform/     数据中台（大数据处理 + 数据服务）
│   ├── data-service   数据服务 API
│   ├── spark-jobs     Spark 离线任务
│   └── connectors     Kafka Connect 接入层
├── frontend/          Vue 前端（前台 + 后台 + 中台页面）
└── interview-notes/   面试笔记
```

---

## 二、当前完成情况

### hana-cloud（电商微服务）✅ 基础完成
- [x] 网关统一路由（Gateway）
- [x] 用户服务：登录、注册、用户查询
- [x] 商品服务：列表、详情、品牌、上下架
- [x] 订单服务：订单列表、详情、购物车概览
- [x] 后台服务：仪表盘、商品管理、订单管理
- [ ] 统一鉴权（JWT + 网关过滤器）
- [ ] Redis 缓存集成
- [ ] RocketMQ 异步下单
- [ ] Feign 服务间调用（admin 聚合 product/order）

### hana-platform（数据中台）⚠️ 雏形阶段
- [x] ODS 层：Kafka → HDFS（Spark Streaming，3个 Python 脚本）
- [x] Hive ODS DDL 建表语句
- [ ] DWD 层数据清洗（Spark SQL）
- [ ] DWS 层指标汇总（用户/商品/订单分析）
- [ ] ADS 层报表输出
- [ ] 数据服务 API（data-service）
- [ ] DolphinScheduler 任务调度配置
- [ ] ClickHouse 写入（离线报表存储）

### frontend（前端）⚠️ 已有骨架
- [ ] 与 hana-cloud 接口联调
- [ ] 与 hana-platform 数据服务联调
- [ ] 前台商城页面完善
- [ ] 后台管理页面完善
- [ ] 数据中台可视化页面

---

## 三、下一步推进计划

### 阶段一：hana-cloud 功能补齐（预计 1 周）

| 优先级 | 任务 | 说明 |
|--------|------|------|
| 高 | JWT 统一鉴权 | 网关过滤器拦截 + token 解析 |
| 高 | Redis 缓存 | 商品详情、用户 session 缓存 |
| 中 | Feign 服务调用 | admin-service 聚合其他服务数据 |
| 中 | RocketMQ 异步下单 | 订单创建解耦，提升并发能力 |
| 低 | 接口文档 | Swagger/Knife4j 统一文档 |

### 阶段二：hana-platform 数据链路打通（预计 2 周）

| 优先级 | 任务 | 说明 |
|--------|------|------|
| 高 | DWD 数据清洗 | Spark SQL 清洗 ODS 原始数据 |
| 高 | DWS 指标汇总 | 用户活跃、商品销量、订单金额 |
| 高 | ADS 报表输出 | 写入 ClickHouse 供前端查询 |
| 中 | data-service API | RESTful 接口暴露 ADS 数据 |
| 中 | DolphinScheduler | 配置每日定时调度任务 |
| 低 | 数据质量监控 | 异常数据告警、数据量统计 |

### 阶段三：前端联调与完善（预计 1 周）

| 优先级 | 任务 | 说明 |
|--------|------|------|
| 高 | hana-cloud 接口联调 | 前台商城 + 后台管理完整流程 |
| 高 | 数据中台页面 | 图表展示 ADS 层报表数据 |
| 中 | 前台商城完善 | 商品搜索、购物车、下单流程 |
| 低 | UI 优化 | 响应式布局、加载动画 |

---

## 四、技术亮点梳理（面试用）

### hana-cloud 亮点
1. **微服务架构**：Spring Cloud Gateway + Nacos 服务注册发现
2. **统一鉴权**：JWT + 网关过滤器，无状态认证
3. **缓存方案**：Redis 多级缓存，解决热点商品查询
4. **异步解耦**：RocketMQ 异步下单，削峰填谷
5. **服务治理**：Feign + Sentinel 熔断降级

### hana-platform 亮点
1. **数据分层**：ODS → DWD → DWS → ADS 标准数仓分层
2. **实时接入**：Kafka + Spark Streaming 实时数据采集
3. **离线计算**：Spark SQL 大规模数据清洗与聚合
4. **OLAP 查询**：ClickHouse 列式存储，毫秒级报表查询
5. **任务调度**：DolphinScheduler 可视化任务编排

---

## 五、面试话术准备

### 项目介绍（1 分钟版）
> Hana 是我独立开发的全栈项目组合，包含两个子系统：
> 1. **hana-cloud**：基于 Spring Cloud 的电商微服务平台，涵盖用户、商品、订单、网关等核心服务，实现了 JWT 鉴权、Redis 缓存、RocketMQ 异步下单等功能。
> 2. **hana-platform**：大数据中台，基于 Kafka + Spark + Hive + ClickHouse 构建完整数据链路，实现从数据采集到报表输出的全流程处理。

### 常见追问准备
- 为什么选择 Spring Cloud 而不是 Dubbo？
- Kafka 和 RocketMQ 的区别，为什么用 RocketMQ？
- Redis 缓存如何解决缓存击穿/穿透/雪崩？
- Spark Streaming 和 Flink 的区别？
- ClickHouse 为什么查询快？

---

## 六、里程碑时间线

```
2025-03 Week 1：hana-cloud 鉴权 + 缓存完成
2025-03 Week 2：hana-cloud 全功能完成 + 联调
2025-03 Week 3：hana-platform DWD/DWS/ADS 完成
2025-03 Week 4：data-service + 前端联调完成
2025-04 Week 1：项目整体收尾 + 面试笔记完善
2025-04 Week 2：开始面试
```

---

*持续更新中...*
