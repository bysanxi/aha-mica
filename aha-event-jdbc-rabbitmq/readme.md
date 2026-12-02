# aha-event-jdbc-rabbitmq

English | [简体中文](readme.zh-CN.md)

Add `com.kitaha.mica:aha-event-jdbc-rabbitmq` and import `com.kitaha.mica.event.jdbcrabbitmq.JdbcRabbitMQConfiguration` in the Spring application. The configuration wires the JDBC outbox publisher and RabbitMQ subscriber. Run CDC with the `RabbitMQ` profile to forward outbox messages.

[Spring Boot integration](../docs/design/spring-integration.md) · [RabbitMQ and ZooKeeper settings](../docs/deployment/cdc.md)
