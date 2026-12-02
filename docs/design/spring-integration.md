# Spring Boot integration

English | [简体中文](spring-integration.zh-CN.md)

Import the `com.kitaha.mica:aha-mica:1.0.0` BOM in the application POM and use JDK 21 and Spring Boot 4.0.3. The quickstart shows a complete domain-event example with MySQL and Redis Streams. [Project quickstart](../../README.md)

## Choose application dependencies

- **Publish domain events.** Add `aha-spring-event-publisher-starter` and `aha-spring-producer-jdbc`. Import `TramMessageProducerJdbcConfiguration` to write messages through JDBC. The publisher needs a database connection and an outbox table.
- **Publish and subscribe.** Add `aha-spring-event-starter` and the JDBC transport module for the broker. Import the corresponding configuration below. For SQL-backed deduplication, also include `aha-spring-consumer-jdbc` when it is not already a transitive dependency.
- **Send or consume messages directly.** Use the same transport and deduplication configuration with `MessageProducer` and `MessageConsumer`. The domain-event starter is needed when using `DomainEventPublisher` or `DomainEventDispatcher`.

### Transport configurations

- Redis Streams uses `aha-event-jdbc-redis` and `TramJdbcRedisConfiguration`.
- Kafka uses `aha-event-jdbc-kafka` and `TramJdbcKafkaConfiguration`. This artifact already includes `aha-spring-consumer-jdbc`.
- RabbitMQ uses `aha-event-jdbc-rabbitmq` and `JdbcRabbitMQConfiguration`.
- ActiveMQ uses `aha-event-jdbc-activemq` and `TramJdbcActiveMQConfiguration`.
- RocketMQ uses `aha-event-jdbc-rocketmq` and `JdbcRocketMQConfiguration`.

Configure the application and CDC for the same broker and applicable partition count. Publishers and subscribers use the same channel mapping. Publisher-side settings such as the JDBC driver and `eventuate.database.schema` also need to match the location of the publisher's outbox table. [Broker settings and CDC profiles](../deployment/cdc.md)

## Send and receive a plain message

Inject `MessageProducer` into a Spring service. Call it from the business transaction when the message belongs to the corresponding update. In this example `payload` and `orderId` are strings. Set the partition key explicitly if messages for a given order should share a partition. The imports for the message types are `com.kitaha.mica.event.messaging.common.Message` and `com.kitaha.mica.event.messaging.producer.MessageBuilder`.

```java
producer.send("order-updates", MessageBuilder.withPayload(payload)
        .withHeader(Message.PARTITION_ID, orderId)
        .build());
```

Register a subscription after configuring its transport and a `DuplicateMessageDetector` bean. Retain the returned `MessageSubscription` for shutdown. A Spring bean can call `unsubscribe()` automatically when the application closes.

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

The handler receives a `Message` with an ID, headers, and payload. For domain events, the dispatcher adds routing by aggregate type and event type and deserializes the payload to the registered event class. [Transactional messaging design](transactional-messaging.md)

## Choose a deduplication strategy

- **SQL-backed deduplication.** `aha-spring-consumer-jdbc` auto-configures `SqlTableBasedDuplicateMessageDetector` when there is no other detector bean. It records message IDs in `received_messages` and runs the handler in the same database transaction. Configure `spring.datasource.driver-class-name` so Aha Mica can select the SQL dialect.
- **Transaction only.** Import `TransactionalNoopDuplicateMessageDetectorConfiguration` from `aha-spring-consumer-jdbc` to run each handler in a transaction. The handler implements its own idempotency.
- **Handler-managed idempotency.** Import `TramNoopDuplicateMessageDetectorConfiguration` from `aha-spring-consumer-common` when the application handles idempotency and transaction boundaries, or provide a custom `DuplicateMessageDetector` bean.

When Aha Mica manages the consumer transaction, database changes that must commit with the deduplication record need to join that transaction. A separate transaction such as `REQUIRES_NEW` can commit independently, so its work must have its own idempotency guarantees.

## Customize message processing

- **Channel mapping.** A `ChannelMapping` bean translates logical destinations on send and logical channels on subscribe. For example, use `DefaultChannelMapping.builder().with("order-updates", "shipping.orders").build()`. Use the same mapping on both sides and account for existing broker destinations when changing it.
- **Event type mapping.** A `DomainEventNameMapping` bean maps Java event classes to external event names and back. Use stable external names when event classes may move or when publishers and consumers maintain separate class definitions. Keep the payload schema compatible as well.
- **Interceptors.** Register a `MessageInterceptor` bean to add headers or record timings. `preSend` and `postSend` run on the publishing side. `preReceive` and `postReceive` wrap receipt, and `preHandle` and `postHandle` wrap handler execution after deduplication.
- **Decorators.** Register a `MessageHandlerDecorator` bean for behavior that wraps handler execution. Aha Mica sorts decorators by ascending `getOrder()` and advances the chain through `invokeNext(...)`. Built-in order values are `100` for receive hooks, `200` for deduplication, and `300` for handler hooks.
- **Optimistic locking.** Add `aha-spring-optimistic-locking` and import `OptimisticLockingDecoratorConfiguration`. This registers a decorator at order `150` and enables retry on Spring's `OptimisticLockingFailureException`. The implementation is configured for up to ten attempts with a 100 ms backoff. Keep handlers safe to retry.

[Message interceptor interface](../../aha-event-messaging/src/main/java/com/kitaha/mica/event/messaging/common/MessageInterceptor.java) · [Decorator chain](../../aha-event-consumer-common/src/main/java/com/kitaha/mica/event/consumer/common/DecoratedMessageHandlerFactory.java) · [Optimistic locking decorator](../../aha-spring-optimistic-locking/src/main/java/com/kitaha/mica/spring/optimisticlocking/OptimisticLockingDecorator.java)
