# CDC 部署与配置

[English](cdc.md) | 简体中文

`et-event-cdc-service` 是独立运行的 Spring Boot 服务。Reader 从数据库读取变化，Pipeline 决定处理哪张表，传输适配器负责把消息送到目标中间件。默认组合是 MySQL 轮询和 Redis Streams。

具体属性见[配置参考](cdc-reference.zh-CN.md)。投递验证、故障恢复和消息清理见 [CDC 运维手册](cdc-operations.zh-CN.md)。

## 默认启动配置

从 [README](../../README.zh-CN.md) 构建并启动。可执行 JAR 内置以下配置。

- `EVENT_DB_SCHEMA` 默认是 `hisi_gids_eventuate`。`EVENT_DB_URL` 覆盖 JDBC 地址，默认使用本机 MySQL 和这个数据库名。自定义 JDBC 地址时，schema 也应指向消息表所在的数据库。
- `EVENT_DB_USER` 和 `EVENT_DB_PASSWORD` 指定 CDC 的数据库账号。轮询模式需要读取 `message` 表并更新 `published` 字段。
- `EVENT_REDIS_SERVERS` 默认是 `localhost:6379`。启用 Redis 认证时设置 `EVENT_REDIS_PASSWORD`。`eventuate.redis.partitions` 默认是 `2`，订阅方需使用相同的 Redis 实例和分区数。
- `spring.profiles.active` 默认是 `Redis,EventuatePolling`。切换组合时，选择一种传输和所需的读取模式。
- 默认通过 `GET /actuator/health` 查看服务健康状态，通过 `GET /actuator/prometheus` 获取指标，端口是 `7000`。

完整配置见 [CDC 默认配置](../../et-event-cdc-service/src/main/resources/application.properties)。

## 读取方式

- `EventuatePolling` 使用 JDBC 轮询。默认空轮询间隔为 500 毫秒，每次最多取 1000 条，分别通过 `eventuatelocal.cdc.polling.interval.in.milliseconds` 和 `eventuatelocal.cdc.max.events.per.polling` 调整。
- `PostgresWal` 使用 PostgreSQL 逻辑复制。部署时需准备复制权限、复制槽和监控表。显式 Reader 类型为 `postgres-wal`。
- 默认 Reader 在上述两个读取 profile 均未启用时选择 MySQL binlog。部署时需准备数据库的 binlog、复制权限、唯一的 binlog 客户端 ID，以及监控和偏移量存储。显式 Reader 类型为 `mysql-binlog`。
- 显式定义 Reader 时，`type` 取 `polling`、`mysql-binlog` 或 `postgres-wal`。读取方式特有的字段以对应 Reader 的属性类为准。[CDC Reader 实现](../../et-event-cdc-connector-unified/src/main/java/cool/et/mica/event/cdc/connector/unified/pipeline/)

MySQL 日志事件类型和查看命令见 [binlog 说明](../../binlog.zh-CN.md)。

## 选择消息中间件

- `Redis` 使用 `eventuate.redis.servers`、`eventuate.redis.password` 和 `eventuate.redis.partitions`，并通过 Redis 选主。
- `Kafka` 使用 `eventuatelocal.kafka.bootstrap.servers` 配置 Kafka 地址，同时使用 Redis 选主。
- `RocketMQ` 使用 `rocketmq.name-server-address` 配置 NameServer，同时使用 Redis 选主。
- `RabbitMQ` 使用 `rabbitmq.broker.addresses` 或 `rabbitmq.url`，以及 `rabbitmq.username` 和 `rabbitmq.password`。订阅侧使用 `rabbitmq_consistent_hash_exchange` 插件。发布前确认消费队列已绑定到对应交换机。
- `ActiveMQ` 使用 `activemq.url`，认证参数为 `activemq.user` 和 `activemq.password`。`RabbitMQ` 和 `ActiveMQ` 的 CDC 使用 `eventuatelocal.zookeeper.connection.string` 配置 ZooKeeper 选主。

以下配置保留 MySQL 轮询，将消息转发到 Kafka。使用 Redis 选主的部署需指定 Redis 地址和分区数，启用认证时还需指定 Redis 密码。

```properties
spring.profiles.active=Kafka,EventuatePolling
eventuatelocal.kafka.bootstrap.servers=localhost:9092
eventuate.redis.servers=localhost:6379
eventuate.redis.partitions=2
```

现有的 Redis、RabbitMQ 和 ActiveMQ 配置文件展示了多管道组织方式。使用前需核对数据库名、账号、地址和 profile。[配置示例](../../examples/cdc/)

## 一个 Reader 读取多套发件箱

单库场景可用默认 Reader 和 Pipeline。若同一个 MySQL 实例有多个发布库，可配置一个 Reader 和多个 Pipeline。每个 Pipeline 用 `reader` 指定 Reader 名称，用 `eventuateDatabaseSchema` 指定发件箱所在的 schema。独立数据库实例各自配置 Reader。

下例假设 `orders_service` 和 `billing_service` 都已初始化 `message` 表，Reader 的数据库账号可以访问这两个 schema。将以下内容保存为外部 `cdc.properties`。

```properties
spring.profiles.active=Redis,EventuatePolling

eventuate.cdc.reader.primary.type=polling
eventuate.cdc.reader.primary.dataSourceUrl=jdbc:mysql://localhost:3306/orders_service?serverTimezone=UTC
eventuate.cdc.reader.primary.dataSourceUserName=${EVENT_DB_USER}
eventuate.cdc.reader.primary.dataSourcePassword=${EVENT_DB_PASSWORD}
eventuate.cdc.reader.primary.dataSourceDriverClassName=com.mysql.cj.jdbc.Driver
eventuate.cdc.reader.primary.leadershipLockPath=/mica/cdc/primary
eventuate.cdc.reader.primary.outboxId=1

eventuate.cdc.pipeline.orders.type=eventuate-tram
eventuate.cdc.pipeline.orders.reader=primary
eventuate.cdc.pipeline.orders.eventuateDatabaseSchema=orders_service
eventuate.cdc.pipeline.orders.sourceTableName=message

eventuate.cdc.pipeline.billing.type=eventuate-tram
eventuate.cdc.pipeline.billing.reader=primary
eventuate.cdc.pipeline.billing.eventuateDatabaseSchema=billing_service
eventuate.cdc.pipeline.billing.sourceTableName=message
```

`eventuate-tram` 是当前代码识别的 `message` 表管道类型值。同一逻辑 Reader 的副本共用锁路径，独立运行的 Reader 使用各自的路径。

设好 `EVENT_DB_USER`、`EVENT_DB_PASSWORD` 和 Redis 地址后，在项目根目录启动：

```sh
java -jar et-event-cdc-service/target/et-event-cdc-service-1.0.0-exec.jar --spring.config.additional-location=file:./cdc.properties
```

## 验证和排查

1. **检查业务事务。** 在发布方使用的 schema 中查询 `message` 表，核对新消息和 `destination`。业务更新和消息均未出现时，检查事务是否回滚。
2. **检查 CDC 投递。** 轮询模式下查看 `published` 是否变为 `1`。长时间停在 `0` 时，核对 Reader、锁路径、源 schema、数据库权限和中间件连接。
3. **检查消费匹配。** 已投递但处理器未执行时，检查中间件地址、分区、聚合类型、事件类型和订阅 ID。启用 JDBC 去重时，可用 `consumer_id` 和 `message_id` 查询 `received_messages`。
4. **检查积压。** 对正确的发件箱 schema 执行下列查询，再结合 CDC 日志和指标观察积压是否持续增长。

```sql
SELECT COUNT(*) AS pending_messages FROM message WHERE published = 0;
```

事务边界和重复投递机制见 [事务消息设计与实现](../design/transactional-messaging.zh-CN.md)。
