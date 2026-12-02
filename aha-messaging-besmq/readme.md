# BESMQ interfaces

English | [简体中文](readme.zh-CN.md)

The BESMQ modules retain their configuration, consumer, and producer interfaces for compile-time compatibility. Publishing and creating a consumer currently return an unsupported-operation error.

```yaml
besmq:
  broker:
    addresses: localhost:5672
```

[CDC deployment and configuration](../docs/deployment/cdc.md)
