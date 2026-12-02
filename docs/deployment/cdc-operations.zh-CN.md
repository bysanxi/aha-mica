# CDC 运维手册

[English](cdc-operations.md) | 简体中文

本页适用于已配置并启动 CDC 的环境。[部署指南](cdc.zh-CN.md) · [配置参考](cdc-reference.zh-CN.md)

## 部署后验证投递

1. 核对 Reader 的 JDBC 连接、schema 和中间件访问权限。多实例 CDC 应能访问同一选主后端，同一逻辑 Reader 的副本使用同一个锁路径。
2. 查看 `GET /actuator/health` 和 CDC 日志。Reader 健康检查会报告处理错误和连接问题，也能给出等待选主的信息。其他副本持有锁时，被动副本可能处于空闲状态。
3. 发布一条带有已知 ID 或聚合 ID 的业务事件。依次验证发件箱记录、中间件目的地和订阅方的业务结果。服务健康和中间件发送成功分别只覆盖链路中的一段。

在独立环境中验证完整链路，见[本地订单示例](local-smoke-test.zh-CN.md)。

## 定位投递中断的位置

- **没有发件箱记录。** 确认业务事务是否提交、是否调用了发布器，以及实际使用的数据源和 schema。
- **轮询下发件箱记录一直待发。** 检查活跃 Reader、数据库权限、中间件连接、源 schema 和表名。按目的地统计待发记录，判断是普遍积压还是集中在某个目的地。
- **中间件有消息但处理器未执行。** 核对通道映射、队列绑定或分区、订阅 ID 和事件类型。使用 JDBC 去重时，再用订阅 ID 和消息 ID 查询 `received_messages`。
- **处理器执行了多次。** 核对副本间的订阅 ID 是否一致、是否启用了数据库去重或自定义去重，以及去重记录是否已被清理。数据库事务之外的副作用需要由应用保证幂等。

```sql
SELECT destination, COUNT(*) AS pending_messages
FROM message
WHERE published = 0
GROUP BY destination;
```

使用轮询时，`GET /actuator/prometheus` 暴露由 Micrometer 记录的指标，例如 `eventuate.cdc.polling.query`、`eventuate.cdc.polling.publishing` 和 `eventuate.cdc.polling.marking`。可对比查询、发送和更新状态三个阶段的耗时。轮询的 published 计数器在记录状态更新完成前按查询选中的行累加。单条消息的投递结果应结合发件箱和订阅方状态确认。[轮询实现](../../aha-event-cdc-connector-polling/src/main/java/com/kitaha/mica/event/cdc/local/polling/PollingDao.java)

## 重启时保留处理进度

轮询从 `published = 0` 的记录继续。MySQL binlog 用 Reader 的偏移量键查询 JDBC `offset_store` 记录。PostgreSQL WAL 的进度与配置的复制槽关联。发布和重启时保留这些记录与复制槽。如果已保存的位置不可用，应先核实可用的数据库日志历史，再选择恢复点。较早的位置可能重放消息，较晚的位置可能跳过消息。[Reader 和 Pipeline 配置](cdc-reference.zh-CN.md)

## 启用清理前核对保留期

在 `eventuate.cdc.cleaner.<名称>.<字段>` 下定义清理任务。`pipeline` 可以引用命名管道的连接与 schema，`pipeline=default` 则使用默认管道。为清理任务单独配置连接时，使用 `dataSourceUrl`、`dataSourceUserName`、`dataSourcePassword`、`dataSourceDriverClassName`，并可指定 `eventuateSchema`。

- `messageCleaningEnabled` 和 `receivedMessageCleaningEnabled` 默认均为 `false`。
- `messagesMaxAgeInSeconds` 和 `receivedMessagesMaxAgeInSeconds` 默认均为两天，`intervalInSeconds` 默认是 60 秒。
- 清理任务操作所配置 schema 下的 `message` 和 `received_messages`，按 `creation_time` 判断删除范围，超期的未投递消息也可能被删除。如果投递延迟可能超过保留期，应保持发件箱清理关闭。
- 删除 `received_messages` 记录会同时移除对应的去重历史。根据可接受的停机时间和可能重放的最早消息确定保留期。

[清理配置](../../aha-event-cdc-connector-unified/src/main/java/com/kitaha/mica/event/cdc/connector/unified/pipeline/common/properties/MessageCleanerProperties.java) · [清理实现](../../aha-event-cdc-connector-unified/src/main/java/com/kitaha/mica/event/cdc/connector/unified/pipeline/MessageCleaner.java)
