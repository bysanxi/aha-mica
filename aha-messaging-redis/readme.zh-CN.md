# Redis Streams 传输

[English](readme.md) | 简体中文

`aha-messaging-redis-spring-common` 提供公共 Redis 配置。`aha-messaging-redis-spring-producer` 和 `aha-messaging-redis-spring-consumer` 分别提供发布和订阅。

```properties
eventuate.redis.servers=localhost:6379
eventuate.redis.partitions=2
```

CDC 服务和订阅应用使用相同的 Redis 实例及分区数。Redis 启用认证时设置 `eventuate.redis.password`。[本地运行订单示例](../docs/deployment/local-smoke-test.zh-CN.md)
