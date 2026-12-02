# 在本地运行订单示例

[English](local-smoke-test.md) | 简体中文

将发布方和订阅方运行在同一个 Spring Boot 应用中，另行启动 CDC 服务。本指南验证从 MySQL 提交业务更新，经 Redis Streams，到领域事件处理器的整个链路。使用独立的开发数据库和 Redis 实例。

## 准备 MySQL 和 Redis

1. 启动 MySQL，并在 `localhost:6379` 启动支持 Streams 的 Redis 实例。
2. 创建空的 MySQL schema `aha_mica`，给示例账号授予测试表的读写权限。在 `aha_mica` 中执行 [Aha Mica 建表脚本](../../db/mysql/schema.sql)，再创建示例业务表并插入两条订单。

```sql
CREATE TABLE orders (
    id BIGINT PRIMARY KEY,
    status VARCHAR(16) NOT NULL
) ENGINE=InnoDB;

INSERT INTO orders (id, status) VALUES (101, 'PENDING'), (102, 'PENDING');
```

## 启动 CDC

先用 JDK 21 在 Aha Mica 仓库根目录执行 `mvn clean install`，然后在该目录启动 CDC。把下面的数据库账号和密码替换为本地配置。

```powershell
$env:EVENT_DB_SCHEMA = 'aha_mica'
$env:EVENT_DB_USER = 'mica_demo'
$env:EVENT_DB_PASSWORD = 'YOUR_DB_PASSWORD'
java -jar aha-event-cdc-service/target/aha-event-cdc-service-1.0.0-exec.jar
```

访问 `http://localhost:7000/actuator/health` 检查状态。本例使用默认的 `Redis,EventuatePolling` profiles。

## 创建示例应用

创建独立的 Maven 项目 `mica-demo`，使用以下 `pom.xml`。

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>4.0.3</version>
        <relativePath/>
    </parent>
    <groupId>example</groupId>
    <artifactId>mica-demo</artifactId>
    <version>1.0.0</version>

    <properties>
        <java.version>21</java.version>
    </properties>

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
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-webmvc</artifactId>
        </dependency>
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

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

从[项目快速开始](../../README.zh-CN.md#在-spring-boot-应用中使用)复制 `OrderConfirmed`、`OrderService` 和 `OrderEventConfiguration` 三个示例，分别保存为 `src/main/java/example/orders/events/OrderConfirmed.java`、`src/main/java/example/orders/OrderService.java` 和 `src/main/java/example/orders/OrderEventConfiguration.java`。在 `src/main/java/example/orders/DemoApplication.java` 中添加入口和 HTTP 接口。

```java
package example.orders;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}

@RestController
class OrderController {

    private final OrderService orders;

    OrderController(OrderService orders) {
        this.orders = orders;
    }

    @PostMapping("/orders/{orderId}/confirm")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void confirm(@PathVariable("orderId") long orderId) {
        orders.confirm(orderId);
    }
}
```

创建 `src/main/resources/application.properties`。

```properties
server.port=8080
spring.datasource.url=jdbc:mysql://localhost:3306/aha_mica?serverTimezone=UTC
spring.datasource.username=${EVENT_DB_USER}
spring.datasource.password=${EVENT_DB_PASSWORD}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
eventuate.database.schema=aha_mica
eventuate.redis.servers=localhost:6379
eventuate.redis.partitions=2
```

在第二个 PowerShell 窗口中进入示例应用的 Maven 项目目录并启动。

```powershell
$env:EVENT_DB_USER = 'mica_demo'
$env:EVENT_DB_PASSWORD = 'YOUR_DB_PASSWORD'
mvn spring-boot:run
```

## 验证投递与恢复

在另一个终端发起请求。

```powershell
curl.exe -i -X POST http://localhost:8080/orders/101/confirm
```

接口返回 HTTP `204`。逐步核对数据库状态。订单状态应为 `CONFIRMED`，发件箱中应出现一条目的地为 `orders`、`orderId` 为 `101` 的消息。CDC 发送成功后，`published` 应为 `1`。订阅方应输出 `Confirmed order 101`，并在 `received_messages` 中记录消息 ID。

```sql
SELECT id, status FROM orders WHERE id = 101;

SELECT id, destination, published, payload
FROM message
WHERE destination = 'orders'
ORDER BY creation_time DESC
LIMIT 5;

SELECT consumer_id, message_id
FROM received_messages
WHERE consumer_id = 'fulfillment-orders';
```

验证延迟投递时，先停止 CDC，再确认订单 `102`。订单变更与发件箱记录应一起提交，此时该记录保持 `published = 0`。使用相同配置重启 CDC 后，确认记录变为 `1`，并检查订阅方输出 `Confirmed order 102`。如果其中一步停滞，可按 [CDC 运维手册](cdc-operations.zh-CN.md)排查。
