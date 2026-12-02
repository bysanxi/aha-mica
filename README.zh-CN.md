# Aha Mica

[English](README.md) | 简体中文

Aha Mica 为 Java 和 Spring Boot 服务提供事务消息和领域事件能力。微服务更新自己的数据库后，如果在发送消息前发生故障，下游服务就可能收不到通知，即使业务数据已经提交。

Aha Mica 采用事务发件箱（Transactional Outbox）模式，将业务变更和待发消息写入同一个本地数据库事务。事务提交后，独立运行的变更数据捕获（CDC）服务把消息转发到消息中间件。订阅方可以通过 JDBC 去重，将去重记录和本地业务写入放在同一个事务中提交。

应用可以按命名通道收发普通消息，也可以按聚合类型发布和订阅领域事件。例如，订单服务发布订单确认事件，履约服务据此安排发货，查询服务更新自己的订单视图。各服务分别管理自己的数据，并在各自的事务中处理事件。

## 文档导航

- 了解事务边界、领域事件、CDC 转发和消费去重。[事务消息设计](docs/design/transactional-messaging.zh-CN.md)
- 运行订单示例并验证发件箱、CDC 和订阅链路。[本地运行示例](docs/deployment/local-smoke-test.zh-CN.md)
- 选择 Maven 依赖、收发消息和扩展消息处理。[Spring Boot 接入指南](docs/design/spring-integration.zh-CN.md)
- 部署 CDC、选择中间件和配置多条管道。[CDC 部署指南](docs/deployment/cdc.zh-CN.md)
- 查阅默认设置、Reader 字段和 Pipeline 属性。[CDC 配置参考](docs/deployment/cdc-reference.zh-CN.md)
- 验证投递并管理偏移量、指标和保留期。[CDC 运维手册](docs/deployment/cdc-operations.zh-CN.md)

## 工作原理

```mermaid
flowchart LR
    P["发布方"] -->|"同一个数据库事务"| DB["业务数据 + message 表"]
    DB -->|"读取已提交的消息"| C["CDC 服务"]
    C -->|"转发消息"| MQ["消息中间件"]
    MQ -->|"投递事件"| S["订阅方"]
```

1. 发布方在同一个本地事务中更新业务表，并通过 JDBC 将待发送的消息写入 `message` 表。事务回滚时，这条消息也会回滚。
2. CDC 服务读取已提交的消息，再投递到消息中间件。仓库的默认配置使用 MySQL 轮询和 Redis Streams，也提供 MySQL binlog 与 PostgreSQL WAL 的读取实现。
3. 订阅方按聚合类型和事件类型分派消息。消息可能重复投递。使用 JDBC 去重时，Aha Mica 在 `received_messages` 表中按订阅 ID 和消息 ID 记录处理结果。处理器的数据库写入可以与去重记录处于同一个事务中，外部调用需要各自处理幂等。

应用可以通过 `DomainEventPublisher` 发布领域事件，并通过 `DomainEventDispatcher` 注册事件处理器。需要直接收发消息时，使用 `MessageProducer` 和 `MessageConsumer` API。

## 构建并启动 CDC

### 构建

`aha-mica` 仓库使用 JDK 21、Maven 和 Spring Boot 4.0.3 独立构建。Maven BOM 坐标为 `com.kitaha.mica:aha-mica:1.0.0`。

在仓库根目录运行：

```sh
mvn -version
mvn clean install
```

确认 Maven 使用 JDK 21。`install` 会把父 POM 和组件安装到本地 Maven 仓库，供后续的业务项目引用。

升级已有应用时，按本文更新 Maven 坐标和 Java 导入。CDC 应用名为 `aha-event-cdc-service`。默认数据库为 `aha_mica`。已有部署如需更换数据库，请在切换前迁移发件箱、去重记录与 CDC 偏移量。

### 运行 MySQL + Redis 示例

1. 准备 MySQL 和支持 Streams 的 Redis 实例。执行 `` CREATE DATABASE `aha_mica` `` 创建开发数据库，在该数据库中执行 [MySQL 建表脚本](db/mysql/schema.sql)。脚本中的 `message` 表使用应用生成的消息 ID，这套示例的业务应用沿用该模式。
2. 配置数据库和 Redis 连接。CDC 默认连接本机 MySQL 和 Redis。数据库账号需能读取和更新发件箱表。

```powershell
$env:EVENT_DB_USER = 'eventuate'
$env:EVENT_DB_PASSWORD = 'YOUR_DB_PASSWORD'
$env:EVENT_REDIS_SERVERS = 'localhost:6379'
java -jar aha-event-cdc-service/target/aha-event-cdc-service-1.0.0-exec.jar
```

数据库名可通过 `EVENT_DB_SCHEMA` 设置，完整 JDBC 地址可通过 `EVENT_DB_URL` 覆盖。Redis 启用认证时设置 `EVENT_REDIS_PASSWORD`。服务默认使用 `Redis,EventuatePolling` profiles，在 `http://localhost:7000/actuator/health` 提供健康检查。配置项和默认值见 [CDC 默认配置](aha-event-cdc-service/src/main/resources/application.properties)。

## 在 Spring Boot 应用中使用

以下示例在 Spring Boot 应用中使用上一节准备的 MySQL 和 Redis Streams。在应用的 `application.properties` 中填入实际连接参数：

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/aha_mica?serverTimezone=UTC
spring.datasource.username=eventuate
spring.datasource.password=${EVENT_DB_PASSWORD}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

eventuate.database.schema=aha_mica
eventuate.redis.servers=localhost:6379
eventuate.redis.partitions=2
```

订阅方的 Redis 地址和分区数需与 CDC 一致，启用认证时还需配置 `eventuate.redis.password`。消息表所在 schema 与 CDC 配置保持一致，JDBC 去重所用的 schema 也需包含 `received_messages` 表。

### 添加 Maven 依赖

在业务项目 POM 的 `<project>` 中导入 Aha Mica 的依赖管理，并添加以下依赖：

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>com.kitaha.mica</groupId>
            <artifactId>aha-mica</artifactId>
            <version>1.0.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<dependencies>
    <dependency>
        <groupId>com.kitaha.mica</groupId>
        <artifactId>aha-spring-event-starter</artifactId>
    </dependency>
    <dependency>
        <groupId>com.kitaha.mica</groupId>
        <artifactId>aha-event-jdbc-redis</artifactId>
    </dependency>
    <dependency>
        <groupId>com.kitaha.mica</groupId>
        <artifactId>aha-spring-consumer-jdbc</artifactId>
    </dependency>
</dependencies>
```

这组依赖适用于同一应用同时发布和订阅事件。仅发布事件的应用可以使用 `aha-spring-event-publisher-starter` 和 `aha-spring-producer-jdbc`，并通过 `@Import(TramMessageProducerJdbcConfiguration.class)` 装配 JDBC 发布器。

### 发布领域事件

订单确认事件实现 `DomainEvent`。发布方和订阅方共享这个事件定义。默认事件类型取类的全限定名。

```java
package example.orders.events;

import com.kitaha.mica.event.common.DomainEvent;

public record OrderConfirmed(long orderId) implements DomainEvent {
}
```

在 Spring 管理的事务方法中更新订单并发布事件。示例假定业务数据库已有 `orders` 表和待确认的订单记录。业务写入和发件箱写入使用同一个数据源和事务管理器。

```java
package example.orders;

import com.kitaha.mica.event.publisher.DomainEventPublisher;
import example.orders.events.OrderConfirmed;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderService {

    private final JdbcTemplate jdbc;
    private final DomainEventPublisher publisher;

    public OrderService(JdbcTemplate jdbc, DomainEventPublisher publisher) {
        this.jdbc = jdbc;
        this.publisher = publisher;
    }

    @Transactional
    public void confirm(long orderId) {
        int updated = jdbc.update(
                "UPDATE orders SET status = ? WHERE id = ? AND status = ?",
                "CONFIRMED", orderId, "PENDING");
        if (updated == 1) {
            publisher.publish("orders", orderId, List.of(new OrderConfirmed(orderId)));
        }
    }
}
```

### 订阅领域事件

导入 Redis 传输配置并注册 `DomainEventDispatcher` Bean。发布方和订阅方可以部署在同一个应用中，也可以各自部署。

```java
package example.orders;

import com.kitaha.mica.event.jdbcredis.TramJdbcRedisConfiguration;
import com.kitaha.mica.event.subscriber.DomainEventDispatcher;
import com.kitaha.mica.event.subscriber.DomainEventDispatcherFactory;
import com.kitaha.mica.event.subscriber.DomainEventHandlersBuilder;
import example.orders.events.OrderConfirmed;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(TramJdbcRedisConfiguration.class)
public class OrderEventConfiguration {

    @Bean
    DomainEventDispatcher orderEventDispatcher(DomainEventDispatcherFactory factory) {
        return factory.make("fulfillment-orders",
                DomainEventHandlersBuilder.forAggregateType("orders")
                        .onEvent(OrderConfirmed.class, event -> System.out.println(
                                "Confirmed order " + event.getEvent().orderId()))
                        .build());
    }
}
```

发布与订阅共用 `orders` 作为聚合类型。`fulfillment-orders` 是这组处理器的订阅 ID，部署和重启时应保持稳定。在已有应用里移动事件类时，应先核对历史消息使用的事件类型和聚合类型。

### 验证消息链路

对一条状态为 `PENDING` 的开发订单调用 `OrderService.confirm(orderId)` 并提交事务。提交后可以在 `message` 表中找到以 `orders` 为目的地的消息。轮询 CDC 投递成功后，`published` 会置为 `1`，订阅处理器会输出订单 ID。

## 主要模块

- [`aha-event`](aha-event/) 提供领域事件 API 和发布、订阅实现。
- [`aha-spring-event-starter`](aha-spring-event-starter/) 聚合 Spring Boot 的事件发布和订阅 Starter。
- [`aha-event-cdc-service`](aha-event-cdc-service/) 是独立的 CDC 服务。
- `aha-messaging-*` 提供不同消息中间件的适配实现，`aha-event-jdbc-*` 将 JDBC 发布器和对应的传输装配到应用中。

CDC 可选择 Redis、Kafka、RabbitMQ、ActiveMQ 或 RocketMQ。BESMQ 模块保留接口，当前传输调用会返回不支持的错误。连接项和部署示例见 [CDC 部署与配置](docs/deployment/cdc.zh-CN.md)。

## 开源许可证

Aha Mica 采用 Apache License 2.0（Apache-2.0）。[许可证全文](README.md#license)
