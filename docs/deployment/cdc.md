# CDC deployment and configuration

English | [简体中文](cdc.zh-CN.md)

`et-event-cdc-service` is a standalone Spring Boot service. A reader reads database changes, a pipeline selects the source table and converts rows, and a transport adapter sends messages to the broker. The default setup polls MySQL and sends to Redis Streams.

Look up exact properties in the [configuration reference](cdc-reference.md). For delivery verification, recovery, and cleanup, see [CDC operations](cdc-operations.md).

## Default startup configuration

The executable JAR contains the following defaults. Build and start it using the [README](../../README.md).

- `EVENT_DB_SCHEMA` defaults to `hisi_gids_eventuate`. `EVENT_DB_URL` overrides the JDBC URL, which defaults to MySQL on localhost using that database name. When overriding the URL, set the schema to the database containing the outbox table.
- `EVENT_DB_USER` and `EVENT_DB_PASSWORD` supply the CDC database credentials. The polling reader needs to read `message` and update its `published` column.
- `EVENT_REDIS_SERVERS` defaults to `localhost:6379`. Set `EVENT_REDIS_PASSWORD` when Redis requires authentication. `eventuate.redis.partitions` defaults to `2`. Configure subscribers with the same Redis instance and partition count.
- `spring.profiles.active` defaults to `Redis,EventuatePolling`. Select one transport and the desired reader mode when changing the setup.
- On the default port `7000`, use `GET /actuator/health` for service health and `GET /actuator/prometheus` for metrics.

[Default CDC configuration](../../et-event-cdc-service/src/main/resources/application.properties)

## Reader modes

- `EventuatePolling` uses JDBC polling. It waits 500 milliseconds on an empty poll and reads up to 1,000 rows at a time by default. Change these settings with `eventuatelocal.cdc.polling.interval.in.milliseconds` and `eventuatelocal.cdc.max.events.per.polling`, respectively.
- `PostgresWal` uses PostgreSQL logical replication. Prepare replication privileges, replication slots, and the monitoring table. The explicit reader type is `postgres-wal`.
- The default reader uses the MySQL binary log when both reader profiles above are inactive. Prepare the binary log, replication privileges, a unique binlog client ID, monitoring, and offset storage. The explicit reader type is `mysql-binlog`.
- When declaring a named reader, set `type` to `polling`, `mysql-binlog`, or `postgres-wal`. The corresponding reader properties class defines the settings specific to that mode. [CDC reader implementation](../../et-event-cdc-connector-unified/src/main/java/cool/et/mica/event/cdc/connector/unified/pipeline/)

For MySQL binlog event types and inspection commands, see the [binary log guide](../../binlog.md).

## Choose a message broker

- `Redis` uses `eventuate.redis.servers`, `eventuate.redis.password`, and `eventuate.redis.partitions`. It also uses Redis for leader election.
- `Kafka` uses `eventuatelocal.kafka.bootstrap.servers` for broker addresses and uses Redis for leader election.
- `RocketMQ` uses `rocketmq.name-server-address` for the NameServer and uses Redis for leader election.
- `RabbitMQ` uses either `rabbitmq.broker.addresses` or `rabbitmq.url`, plus `rabbitmq.username` and `rabbitmq.password`. The subscriber uses the `rabbitmq_consistent_hash_exchange` plugin. Before publishing, confirm that the consumer queues are bound to their exchanges.
- `ActiveMQ` uses `activemq.url`, `activemq.user`, and `activemq.password`. CDC deployments using `RabbitMQ` or `ActiveMQ` use `eventuatelocal.zookeeper.connection.string` to configure ZooKeeper for leader election.

The following configuration keeps MySQL polling and sends messages to Kafka. Deployments using Redis for leader election need a Redis address and partition count. Supply the Redis password when authentication is enabled.

```properties
spring.profiles.active=Kafka,EventuatePolling
eventuatelocal.kafka.bootstrap.servers=localhost:9092
eventuate.redis.servers=localhost:6379
eventuate.redis.partitions=2
```

The Redis, RabbitMQ, and ActiveMQ files show how to organize multiple pipelines. Check database names, credentials, addresses, and profiles before using them. [Configuration examples](../../examples/cdc/)

## Read multiple outboxes with one reader

For a single database, use the default reader and pipeline. If multiple publisher databases are on the same MySQL instance, one reader can serve multiple pipelines. Each pipeline uses `reader` to select its reader and `eventuateDatabaseSchema` to locate its outbox. Configure a separate reader for each independent database instance.

The example assumes that `orders_service` and `billing_service` already have a `message` table and the reader's database user can access both schemas. Save the following settings in an external `cdc.properties` file.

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

`eventuate-tram` is the configured pipeline type for the `message` table. Replicas of a logical reader share a lock path. Independent readers use separate paths.

Set `EVENT_DB_USER`, `EVENT_DB_PASSWORD`, and the Redis address, then start CDC from the repository root.

```sh
java -jar et-event-cdc-service/target/et-event-cdc-service-1.0.0-exec.jar --spring.config.additional-location=file:./cdc.properties
```

## Verification and troubleshooting

1. **Check the business transaction.** Query `message` in the publisher's schema and look for a new row with the expected `destination`. If both the business update and the message are missing, check whether the transaction rolled back.
2. **Check CDC delivery.** In polling mode, check whether `published` becomes `1`. If it stays at `0`, check the reader, lock path, source schema, database permissions, and broker connection.
3. **Check subscription matching.** If CDC delivered a message and the handler did not run, check broker addresses, partitions, aggregate type, event type, and subscription ID. With JDBC deduplication, query `received_messages` by `consumer_id` and `message_id`.
4. **Check the backlog.** Run this query in the outbox schema. Use it alongside CDC logs and metrics to see whether the backlog keeps growing.

```sql
SELECT COUNT(*) AS pending_messages FROM message WHERE published = 0;
```

[Transactional messaging design and implementation](../design/transactional-messaging.md)
