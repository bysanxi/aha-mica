# aha-event-jdbc-rocketmq

English | [简体中文](readme.zh-CN.md)

Add `com.kitaha.mica:aha-event-jdbc-rocketmq` and import `com.kitaha.mica.event.jdbcrocketmq.JdbcRocketMQConfiguration` in the Spring application. The configuration wires the JDBC outbox publisher and RocketMQ subscriber. Run CDC with the `RocketMQ` profile to forward outbox messages.

[Spring Boot integration](../docs/design/spring-integration.md) · [RocketMQ and Redis settings](../docs/deployment/cdc.md)
