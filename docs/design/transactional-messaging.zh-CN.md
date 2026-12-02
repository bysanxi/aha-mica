# 事务消息设计与实现

[English](transactional-messaging.md) | 简体中文

Aha Mica 把服务本地事务中产生的消息交给订阅方。发布方保存业务状态和待发消息，CDC 负责跨进程投递，订阅方负责执行自己的业务事务。

依赖选择、传输配置和扩展方式见 [Spring Boot 接入指南](spring-integration.zh-CN.md)。

## 适用场景

- **业务变更后通知其他服务。** 订单服务确认订单并发布事件，履约服务收到后在自己的事务中处理。
- **维护本地查询模型。** 报表服务订阅事件并更新自己的查询表。查询模型会异步追上业务状态，应用需要考虑这段延迟。
- **协调跨服务流程。** 各参与服务响应事件并发布本地步骤的结果。应用负责定义流程、超时、重试和补偿动作。

表达已经发生的业务事实时使用领域事件。契约由载荷和指定目的地组成时，可以直接使用普通消息。[Spring Boot 接入指南](spring-integration.zh-CN.md)

## 设计思想

业务更新和发送通知要么同时记录，要么一起回滚。Aha Mica 使用业务数据库中的 `message` 表作为事务发件箱（Transactional Outbox），发布方在同一个本地事务中完成业务写入和消息写入。提交后，CDC 异步转发消息。

```mermaid
sequenceDiagram
    participant P as 发布方
    participant D as 数据库
    participant C as CDC
    participant M as 消息中间件
    participant S as 订阅方
    P->>D: 同一事务写入业务表和 message
    D-->>P: 提交本地事务
    C->>D: 读取已提交的待发消息
    C->>M: 投递到消息目的地
    M->>S: 交付消息
    S->>S: 在本地事务中去重并执行业务处理
```

应用使用多个数据源时，业务写入和 JDBC 发布器必须加入同一个本地事务。订阅方的数据库写入也要参加 JDBC 去重所用的事务，才能一起提交或回滚。

## 消息与领域事件

- 通用消息包含目的地、头字段和字符串载荷。调用 `MessageProducer.send(destination, message)` 写入待发消息，调用 `MessageConsumer.subscribe(subscriberId, channels, handler)` 注册通道处理器。可以用 `MessageBuilder.withPayload(payload).build()` 构造消息。
- `DomainEventPublisher` 用聚合类型作为逻辑目的地，将聚合 ID 放入消息头并作为分区键，将事件序列化为 JSON。
- `DomainEventDispatcher` 通过聚合类型订阅消息，根据事件类型找到处理器并反序列化载荷。处理器可以从 `DomainEventEnvelope` 读取事件对象、聚合 ID 和事件 ID。
- 默认事件类型是业务事件类的全限定名。发布方和订阅方可以共享事件定义，也可以用 `DomainEventNameMapping` 显式映射协议中的类型名称。把聚合类型写成显式字符串，可以让通道名独立于业务类包路径。

实现入口见 [领域事件发布器](../../aha-event/src/main/java/com/kitaha/mica/event/publisher/DomainEventPublisherImpl.java)和[领域事件分派器](../../aha-event/src/main/java/com/kitaha/mica/event/subscriber/DomainEventDispatcher.java)。

## JDBC 发布与消息 ID

JDBC 发布器将 `destination`、`headers` 和 `payload` 写入 `message` 表。默认由应用生成消息 ID，仓库的 MySQL 建表脚本使用这一方式。应用如果配置 `eventuate.outbox.id` 以切换到数据库生成 ID，消息表需要有用于生成 ID 的 `dbid` 列，CDC Reader 也需要对应的 outbox ID。使用 README 中的默认建表脚本时，业务发布方使用默认 ID 策略。

实现入口见 [JDBC 发布器](../../aha-event-producer-jdbc/src/main/java/com/kitaha/mica/event/messaging/producer/jdbc/MessageProducerJdbcImpl.java)和 [MySQL 建表脚本](../../db/mysql/schema.sql)。

## CDC 如何转发

1. Reader 读取数据库变化。JDBC 轮询扫描 `published = 0` 的记录，MySQL binlog 和 PostgreSQL WAL Reader 从数据库日志读取变化。
2. Pipeline 绑定 Reader 和源表，将数据行转换为待发送的消息。处理 `message` 表时，使用该行的 `destination` 确定投递目的地。
3. Publisher 使用当前传输适配器发送消息。轮询 Reader 等待发送结果后，将相应记录标为 `published = 1`。日志型 Reader 通过各自的偏移量机制记录进度。
4. Reader 的选主锁决定由哪个 CDC 实例读库。同一个逻辑 Reader 的副本使用相同的选主后端和锁路径，相互独立的 Reader 使用各自的锁路径。

选取读取方式和配置 Reader、Pipeline 的步骤见 [CDC 部署与配置](../deployment/cdc.zh-CN.md)。

## 重复投递与消费事务

如果中间件已接收消息，但 CDC 在更新 `published` 前退出，Reader 重启后可能再次投递该消息。订阅方需要按可能重复投递设计。

启用 `aha-spring-consumer-jdbc` 后，Aha Mica 在调用处理器前尝试插入 `received_messages` 记录。该表通过 `consumer_id` 和 `message_id` 的联合主键判断重复。首次处理时，去重记录和参与事务的业务写入一起提交。业务处理触发事务回滚时，去重记录也会回滚。

同一逻辑订阅的应用实例共用一个订阅 ID，不同用途的处理器使用不同的 ID。HTTP 调用、支付和邮件等跨事务外部操作需要各自处理幂等，可以使用稳定的业务幂等键。

同一聚合的事件使用相同的分区键。实际顺序取决于传输、分区策略和消费并发设置。部署变更需要兼容历史消息时，核对聚合类型、事件类型、订阅 ID 和中间件通道映射。

实现入口见 [JDBC 去重器](../../aha-event-consumer-jdbc/src/main/java/com/kitaha/mica/event/messaging/consumer/jdbc/SqlTableBasedDuplicateMessageDetector.java)。
