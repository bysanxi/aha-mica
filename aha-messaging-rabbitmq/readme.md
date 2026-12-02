# RabbitMQ transport

English | [简体中文](readme.zh-CN.md)

The `aha-messaging-rabbitmq-spring-common` module provides shared broker configuration. The `aha-messaging-rabbitmq-spring-consumer` and `aha-messaging-rabbitmq-spring-producer` modules implement subscription and publishing.

```yaml
rabbitmq:
  broker:
    addresses: localhost:5672
```

[CDC deployment and configuration](../docs/deployment/cdc.md)
