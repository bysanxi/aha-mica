# Transactional messaging design and implementation

English | [简体中文](transactional-messaging.zh-CN.md)

Aha Mica takes messages produced in a service's local transaction and delivers them to subscribers. The publisher stores its business state and outgoing messages. CDC handles delivery between processes, and each subscriber executes its own business transaction.

See the [Spring Boot integration guide](spring-integration.md) for dependencies, transport configuration, and extension points.

## When to use transactional messaging

- **Notify another service after a business change.** An order service confirms an order and emits an event. Fulfillment reacts in its own transaction when the event arrives.
- **Maintain a local read model.** A reporting service subscribes to events and updates its own query tables. The view catches up asynchronously, so applications should account for a delay.
- **Coordinate a workflow across services.** Participants can react to events and publish the outcome of their local steps. The application defines the workflow, timeouts, retries, and compensating actions.

Use a domain event to describe a business fact. Use a plain message when the contract is the payload and the named destination. [Spring Boot integration](spring-integration.md)

## Design

A business update and its outgoing notification must either be recorded together or roll back together. Aha Mica uses the `message` table in the business database as its transactional outbox. The publisher writes the business data and message in the same local transaction. CDC forwards the message asynchronously after the transaction commits.

```mermaid
sequenceDiagram
    participant P as Publisher
    participant D as Database
    participant C as CDC
    participant M as Message broker
    participant S as Subscriber
    P->>D: Write business data and message in one transaction
    D-->>P: Commit the local transaction
    C->>D: Read committed outgoing messages
    C->>M: Send to the message destination
    M->>S: Deliver the message
    S->>S: Deduplicate and handle it in a local transaction
```

In applications with multiple data sources, the business write and the JDBC publisher must join the same local transaction. On the subscriber side, database writes must join the JDBC deduplication transaction to commit or roll back together.

## Messages and domain events

- A message has a destination, headers, and a string payload. `MessageProducer.send(destination, message)` writes the outgoing message. `MessageConsumer.subscribe(subscriberId, channels, handler)` registers a handler for the specified channels. Build a message with `MessageBuilder.withPayload(payload).build()`.
- `DomainEventPublisher` uses the aggregate type as the logical destination. It puts the aggregate ID in the headers as the partition key and serializes the event to JSON.
- `DomainEventDispatcher` subscribes by aggregate type, finds the handler by event type, and deserializes the payload. A handler can read the event object, aggregate ID, and event ID from `DomainEventEnvelope`.
- The default event type is the fully qualified name of the business event class. Publishers and subscribers can share the event definition or map the event names explicitly with `DomainEventNameMapping`. An explicit string for the aggregate type keeps the channel name independent of the business class's package.

[Domain event publisher](../../aha-event/src/main/java/com/kitaha/mica/event/publisher/DomainEventPublisherImpl.java) · [Domain event dispatcher](../../aha-event/src/main/java/com/kitaha/mica/event/subscriber/DomainEventDispatcher.java)

## JDBC publishing and message IDs

The JDBC publisher stores `destination`, `headers`, and `payload` in the `message` table. By default the application generates message IDs, which is the mode used by the repository's MySQL schema. To switch a publishing application to database-generated IDs, configure `eventuate.outbox.id` and use a schema with a `dbid` column that generates IDs. Configure the corresponding outbox ID on the CDC reader as well. Use application-generated IDs with the README's default schema.

[JDBC publisher](../../aha-event-producer-jdbc/src/main/java/com/kitaha/mica/event/messaging/producer/jdbc/MessageProducerJdbcImpl.java) · [MySQL schema](../../db/mysql/schema.sql)

## How CDC forwards messages

1. A reader reads database changes. The JDBC polling reader looks for `published = 0`. The MySQL binlog and PostgreSQL WAL readers read changes from database logs.
2. A pipeline connects a reader to a source table and converts rows to outgoing messages. For the `message` table, the row's `destination` determines where each message is sent.
3. A publisher sends messages through the selected transport adapter. The polling reader waits for the send results, then marks the corresponding rows with `published = 1`. Log readers track progress through their offset mechanisms.
4. A leadership lock controls which CDC instance runs a reader. Replicas of the same logical reader share the election backend and lock path. Independent readers use separate lock paths.

[CDC deployment and configuration](../deployment/cdc.md)

## Redelivery and consumer transactions

If the broker accepts a message and CDC exits before updating `published`, the reader may send it again after restarting. Consumers should account for possible redelivery.

With `aha-spring-consumer-jdbc`, Aha Mica attempts to insert a record into `received_messages` before calling the handler. The table uses the combination of `consumer_id` and `message_id` as its primary key to detect duplicates. The first time a message is handled, the deduplication record and any business writes in that transaction commit together. If business processing rolls back the transaction, the deduplication record rolls back too.

Instances of the same logical subscription share one subscription ID. Handlers serving a different purpose use a different ID. Side effects outside the transaction, such as HTTP requests, payments, and email, need their own idempotency strategy. One option is a stable business idempotency key.

Events for the same aggregate share a partition key. Actual ordering depends on the transport, partitioning, and consumer concurrency. When a deployment must process historical messages, check the aggregate types, event types, subscription IDs, and broker channel mappings.

[JDBC duplicate detector](../../aha-event-consumer-jdbc/src/main/java/com/kitaha/mica/event/messaging/consumer/jdbc/SqlTableBasedDuplicateMessageDetector.java)
