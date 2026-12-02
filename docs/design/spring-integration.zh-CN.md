# Spring Boot 接入指南

[English](spring-integration.md) | 简体中文

在应用 POM 中导入 `com.kitaha.mica:aha-mica:1.0.0` BOM，使用 JDK 21 和 Spring Boot 4.0.3。MySQL 和 Redis Streams 的领域事件示例见[项目快速开始](../../README.zh-CN.md)。

## 选择应用依赖

- **发布领域事件。** 引入 `aha-spring-event-publisher-starter` 和 `aha-spring-producer-jdbc`，导入 `TramMessageProducerJdbcConfiguration` 装配 JDBC 发布器。配置数据库连接并初始化发件箱表。
- **发布和订阅。** 引入 `aha-spring-event-starter` 和相应中间件的 JDBC 传输模块，导入下文对应的配置。需要 JDBC 去重时，如果传输模块没有传递引入 `aha-spring-consumer-jdbc`，则直接添加该依赖。
- **直接收发消息。** 在同样的传输和去重配置下使用 `MessageProducer` 和 `MessageConsumer`。使用 `DomainEventPublisher` 或 `DomainEventDispatcher` 时再引入相应的事件 Starter。

### 传输配置

- Redis Streams 使用 `aha-event-jdbc-redis` 和 `TramJdbcRedisConfiguration`。
- Kafka 使用 `aha-event-jdbc-kafka` 和 `TramJdbcKafkaConfiguration`。该构件已经包含 `aha-spring-consumer-jdbc`。
- RabbitMQ 使用 `aha-event-jdbc-rabbitmq` 和 `JdbcRabbitMQConfiguration`。
- ActiveMQ 使用 `aha-event-jdbc-activemq` 和 `TramJdbcActiveMQConfiguration`。
- RocketMQ 使用 `aha-event-jdbc-rocketmq` 和 `JdbcRocketMQConfiguration`。

应用与 CDC 使用同一套中间件和对应的分区配置，发布方与订阅方使用相同的通道映射。发布方的 JDBC 驱动、`eventuate.database.schema` 等参数需与发件箱表所在数据库一致。[中间件参数与 CDC profiles](../deployment/cdc.zh-CN.md)

## 直接收发消息

将 `MessageProducer` 注入 Spring 服务。如果消息由业务更新产生，在业务事务内发送。示例中的 `payload` 和 `orderId` 都是字符串。若同一订单的消息要落到同一分区，可显式指定分区键。消息类型的导入路径为 `com.kitaha.mica.event.messaging.common.Message` 和 `com.kitaha.mica.event.messaging.producer.MessageBuilder`。

```java
producer.send("order-updates", MessageBuilder.withPayload(payload)
        .withHeader(Message.PARTITION_ID, orderId)
        .build());
```

配置对应的传输和 `DuplicateMessageDetector` Bean 后注册订阅。保留返回的 `MessageSubscription`，便于应用关闭时取消订阅。可由 Spring 在销毁 Bean 时调用 `unsubscribe()`。

```java
package example.messaging;

import com.kitaha.mica.event.jdbcredis.TramJdbcRedisConfiguration;
import com.kitaha.mica.event.messaging.consumer.MessageConsumer;
import com.kitaha.mica.event.messaging.consumer.MessageSubscription;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import java.util.Set;

@Configuration
@Import(TramJdbcRedisConfiguration.class)
public class MessageConfiguration {

    @Bean(destroyMethod = "unsubscribe")
    MessageSubscription orderUpdates(MessageConsumer consumer) {
        return consumer.subscribe("fulfillment-updates", Set.of("order-updates"),
                message -> System.out.println(message.getPayload()));
    }
}
```

处理器收到含有 ID、头字段和内容的 `Message`。使用领域事件时，分派器还会根据聚合类型和事件类型路由，并将内容反序列化为注册的事件类。[事务消息设计](transactional-messaging.zh-CN.md)

## 选择消费去重方式

- **数据库表去重。** 未定义其他去重 Bean 时，`aha-spring-consumer-jdbc` 自动配置 `SqlTableBasedDuplicateMessageDetector`。它在同一个数据库事务中记录 `received_messages` 并执行业务处理。配置 `spring.datasource.driver-class-name` 以选择 SQL 方言。
- **只管理事务。** 从 `aha-spring-consumer-jdbc` 导入 `TransactionalNoopDuplicateMessageDetectorConfiguration`，让 Aha Mica 在事务中运行处理器。处理器自行保证幂等。
- **应用管理幂等。** 从 `aha-spring-consumer-common` 导入 `TramNoopDuplicateMessageDetectorConfiguration`，由应用负责幂等和事务边界，也可以自定义 `DuplicateMessageDetector` Bean。

Aha Mica 管理消费事务时，需要与去重记录一起提交的数据库写入应加入该事务。`REQUIRES_NEW` 等独立事务可以单独提交，因此其中的操作需要各自保证幂等。

## 扩展消息处理

- **通道映射。** 通过 `ChannelMapping` Bean 转换发送和订阅时使用的逻辑通道。例如用 `DefaultChannelMapping.builder().with("order-updates", "shipping.orders").build()` 定义映射。两侧使用一致的映射，变更时核对已有中间件通道。
- **事件类型映射。** 通过 `DomainEventNameMapping` Bean 在 Java 事件类和外部事件类型间双向转换。业务事件类可能移动、或者发布方和订阅方各自维护事件类时，可以使用稳定的外部类型名。同时保持载荷结构兼容。
- **拦截器。** 注册 `MessageInterceptor` Bean 添加消息头或记录耗时。发布方调用 `preSend` 和 `postSend`。`preReceive` 和 `postReceive` 包围消息接收，`preHandle` 和 `postHandle` 包围去重后的处理器执行。
- **装饰器。** 注册 `MessageHandlerDecorator` Bean 为处理器增加包裹逻辑。Aha Mica 按 `getOrder()` 升序排序，通过 `invokeNext(...)` 调用后续链路。内置顺序分别是接收钩子 `100`、去重 `200` 和处理钩子 `300`。
- **乐观锁。** 引入 `aha-spring-optimistic-locking` 并导入 `OptimisticLockingDecoratorConfiguration`。它注册顺序为 `150` 的装饰器，针对 Spring 的 `OptimisticLockingFailureException` 启用重试。实现配置为最多尝试十次，退避 100 毫秒。处理器需要能安全地重复执行。

[消息拦截器接口](../../aha-event-messaging/src/main/java/com/kitaha/mica/event/messaging/common/MessageInterceptor.java) · [装饰器链路](../../aha-event-consumer-common/src/main/java/com/kitaha/mica/event/consumer/common/DecoratedMessageHandlerFactory.java) · [乐观锁装饰器](../../aha-spring-optimistic-locking/src/main/java/com/kitaha/mica/spring/optimisticlocking/OptimisticLockingDecorator.java)
