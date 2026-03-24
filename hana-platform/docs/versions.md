# 数据平台组件版本说明

## 当前版本评估

| 组件 | 当前版本 | 状态 | 说明 |
|------|---------|------|------|
| Zookeeper | 7.5.0 | ✅ 保持 | 与 Kafka 同版本，稳定 |
| Kafka | 7.5.0 | ✅ 保持 | 对应 Kafka 3.5，LTS 稳定版 |
| kafka-connect | 7.5.0 | ✅ 保持 | 与 Kafka 同版本，必须一致 |
| Debezium | 2.4.2 | ✅ 保持 | 支持 MySQL 8.0，稳定 |
| ClickHouse | 24.1 | ⚠️ 建议升级 | 24.3 是 LTS 版，24.1 非 LTS |
| Redis | 7.2-alpine | ✅ 保持 | 7.2 是当前稳定版 |
| MySQL | 8.0 | ✅ 保持 | 最成熟稳定，兼容性最好 |

## 待办
- [ ] 将 ClickHouse 从 `24.1` 升级到 `24.3`（LTS 版本）

## 注意事项
- MySQL 8.4 与 Debezium 2.4.2 不兼容（`SHOW MASTER STATUS` 语法已废弃），请使用 MySQL 8.0
- MySQL 8.0 已配置 `mysql_native_password` 认证方式，兼容性更好
- Kafka 内部通信使用 `kafka:29092`，外部访问使用 `localhost:9092`
