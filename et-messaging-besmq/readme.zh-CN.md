# BESMQ 接口

[English](readme.md) | 简体中文

BESMQ 模块保留配置、消费者和生产者接口，供已有代码编译。当前版本调用发布或创建消费者时会返回不支持的错误。

```yaml
besmq:
  broker:
    addresses: localhost:5672
```

[CDC 部署与配置](../docs/deployment/cdc.zh-CN.md)
