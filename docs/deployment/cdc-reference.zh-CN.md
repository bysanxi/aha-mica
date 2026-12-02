# CDC 配置参考

[English](cdc-reference.md) | 简体中文

本页与 [CDC 部署指南](cdc.zh-CN.md)配合使用。可执行 JAR 默认使用 MySQL 轮询、Redis Streams 和一条读取 `message` 表的管道。可通过 Spring Boot 的外部属性文件覆盖设置。[内置默认配置](../../aha-event-cdc-service/src/main/resources/application.properties)

## 默认 Reader 和 Pipeline

- `spring.profiles.active` 选择中间件和读取方式。JDBC 轮询用 `EventuatePolling`，PostgreSQL WAL 用 `PostgresWal`。两个读取 profile 都未启用时，默认 Reader 使用 MySQL binlog。
- `spring.datasource.url`、`spring.datasource.username`、`spring.datasource.password` 和 `spring.datasource.driver.class.name` 配置默认 Reader 的数据源。CDC 的默认 Reader 使用这里的点分驱动属性名。业务应用装配 Aha Mica JDBC 发布器或消费者时使用 `spring.datasource.driver-class-name`。
- `eventuatelocal.cdc.reader.name` 指定 Reader 名称。`eventuatelocal.cdc.leadership.lock.path` 指定选主锁。JAR 内配置的 Reader 名称为 `mysqlreader`，配置类的默认锁路径为 `/eventuatelocal/cdc/leader`。
- `eventuate.database.schema` 指定源 schema，`eventuatelocal.cdc.source.table.name` 覆盖源表名。`eventuate.cdc.type=EventuateTram` 选择 `message` 表管道。这个值是 Aha Mica 当前的配置接口之一。
- `eventuate.outbox.id` 为 CDC Reader 提供 outbox ID，用于将数据库生成的值组合成消息 ID。JAR 中配置为 `1`。使用仓库提供的字符串 ID 建表脚本时，发布应用沿用应用生成 ID 的方式。[消息 ID 策略](../design/transactional-messaging.zh-CN.md#jdbc-发布与消息-id)

## 命名 Reader

在 `eventuate.cdc.reader.<名称>.<字段>` 下声明 Reader。提供 `type`、`dataSourceUrl`、`dataSourceUserName`、`dataSourcePassword`、`dataSourceDriverClassName`、`leadershipLockPath` 和 `outboxId`。配置中的名称作为 Reader 名称。每个独立运行的 Reader 使用自己的锁路径。

### 轮询

设置 `type=polling`。以下列出命名 Reader 字段以及对应的默认 Reader 配置项。

- `pollingIntervalInMilliseconds` 默认 `500`，有一次轮询未读到记录时等待此时间。默认 Reader 用 `eventuatelocal.cdc.polling.interval.in.milliseconds`。
- `maxEventsPerPolling` 默认 `1000`，限制单次查询的记录数。默认 Reader 用 `eventuatelocal.cdc.max.events.per.polling`。
- `maxAttemptsForPolling` 默认 `100`。默认 Reader 用 `eventuatelocal.cdc.max.attempts.for.polling`。
- `pollingRetryIntervalInMilliseconds` 默认 `500`。默认 Reader 的现有配置键拼写为 `eventuatelocal.cdc.polling.retry.interval.in.milleseconds`。

### MySQL binlog

设置 `type=mysql-binlog`，并提供 `cdcDbUserName`、`cdcDbPassword`、`mySqlBinlogClientUniqueId` 和 `readOldDebeziumDbOffsetStorageTopic`。新 Reader 把最后一项设为 `false`。默认 Reader 分别从 `eventuatelocal.cdc.db.user.name`、`eventuatelocal.cdc.db.password`、`eventuatelocal.cdc.mysql.binlog.client.unique.id` 和 `eventuatelocal.cdc.read.old.debezium.db.offset.storage.topic` 读取这些值。

`offsetStoreKey` 指定偏移量记录的键，缺省时使用 Reader 名称。默认 Reader 用 `eventuatelocal.cdc.offset.store.key` 覆盖。独立 CDC 服务使用 JDBC 的 `offset_store` 表。当前 MySQL Reader 在 `aha_mica` 中创建偏移量存储对象，`monitoringSchema` 则选择监控所用的 schema，源表的 schema 由 Pipeline 决定。启动日志 Reader 前需准备相应的 schema。[MySQL Reader 工厂](../../aha-event-cdc-connector-unified/src/main/java/com/kitaha/mica/event/cdc/connector/unified/pipeline/dblog/mysqlbinlog/factory/MySqlBinlogCdcPipelineReaderFactory.java) · [JDBC 偏移量存储](../../aha-event-cdc-connector/src/main/java/com/kitaha/mica/event/cdc/connector/JdbcOffsetStore.java)

### PostgreSQL WAL

设置 `type=postgres-wal`。命名 Reader 可设置 `postgresReplicationSlotName`（默认 `eventuate_slot`）、`additionalServiceReplicationSlotName`（默认 `eventuate_offset_control_slot`）和 `waitForOffsetSyncTimeoutInMilliseconds`（默认 `60000`）。配置逻辑复制权限，并监控复制槽进度与保留的 WAL。[PostgreSQL Reader 属性](../../aha-event-cdc-connector-unified/src/main/java/com/kitaha/mica/event/cdc/connector/unified/pipeline/dblog/postgreswal/properties/PostgresWalCdcPipelineReaderProperties.java)

## 命名 Pipeline

在 `eventuate.cdc.pipeline.<名称>.<字段>` 下声明 Pipeline。事务发件箱使用 `type=eventuate-tram`，`reader` 引用已声明的 Reader 名称，`eventuateDatabaseSchema` 和 `sourceTableName` 明确源表位置。一台数据库实例上的多个 Pipeline 可以共用一个 Reader。一起配置 Reader 和 Pipeline，确保引用能解析到预期的 Reader。[两套发件箱示例](cdc.zh-CN.md#一个-reader-读取多套发件箱)

## 验证与运维

在每套环境中确认中间件 profile、源 schema、选主后端和 Reader 名称。同一 Reader 的副本保持锁路径与偏移量标识一致，独立 Reader 使用不同的锁及相应的偏移量键或复制槽。[CDC 运维](cdc-operations.zh-CN.md)
