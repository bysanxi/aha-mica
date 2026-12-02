# Redis Streams transport

English | [简体中文](readme.zh-CN.md)

The `aha-messaging-redis-spring-common` module supplies the shared Redis configuration. The `aha-messaging-redis-spring-producer` and `aha-messaging-redis-spring-consumer` modules provide publishing and subscriptions.

```properties
eventuate.redis.servers=localhost:6379
eventuate.redis.partitions=2
```

Use the same Redis instance and partition count for the CDC service and the subscribing application. Set `eventuate.redis.password` when Redis requires authentication. [Run the order example](../docs/deployment/local-smoke-test.md)
