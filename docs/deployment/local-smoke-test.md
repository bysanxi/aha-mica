# Run the order example locally

English | [简体中文](local-smoke-test.zh-CN.md)

Run the publisher and subscriber in a single Spring Boot application alongside the CDC service. This walkthrough checks the path from a committed business update in MySQL through Redis Streams to a domain event handler. Use a disposable development database and an isolated Redis instance.

## Prepare MySQL and Redis

1. Start MySQL and a Redis instance with Streams support on `localhost:6379`.
2. Create an empty MySQL schema named `aha_mica`. Grant the sample database user access to read and write the test tables. Run the [Aha Mica schema script](../../db/mysql/schema.sql) in `aha_mica`, then create the sample business table and seed two orders.

```sql
CREATE TABLE orders (
    id BIGINT PRIMARY KEY,
    status VARCHAR(16) NOT NULL
) ENGINE=InnoDB;

INSERT INTO orders (id, status) VALUES (101, 'PENDING'), (102, 'PENDING');
```

## Start CDC

Build and install Aha Mica first. Run `mvn clean install` with JDK 21 from the Aha Mica repository root, then start CDC from that directory. Replace the database username and password with your local values.

```powershell
$env:EVENT_DB_SCHEMA = 'aha_mica'
$env:EVENT_DB_USER = 'mica_demo'
$env:EVENT_DB_PASSWORD = 'YOUR_DB_PASSWORD'
java -jar aha-event-cdc-service/target/aha-event-cdc-service-1.0.0-exec.jar
```

Check `http://localhost:7000/actuator/health`. Keep the default `Redis,EventuatePolling` profiles for this walkthrough.

## Create the sample application

Create a separate Maven project named `mica-demo`. Use the following `pom.xml`.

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

Copy the `OrderConfirmed`, `OrderService`, and `OrderEventConfiguration` examples from the [project quickstart](../../README.md#use-aha-mica-in-a-spring-boot-application) into `src/main/java/example/orders/events/OrderConfirmed.java`, `src/main/java/example/orders/OrderService.java`, and `src/main/java/example/orders/OrderEventConfiguration.java`, respectively. Add this entry point and HTTP endpoint in `src/main/java/example/orders/DemoApplication.java`.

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

Create `src/main/resources/application.properties`.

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

Run the application from its Maven project directory in a second PowerShell session.

```powershell
$env:EVENT_DB_USER = 'mica_demo'
$env:EVENT_DB_PASSWORD = 'YOUR_DB_PASSWORD'
mvn spring-boot:run
```

## Verify delivery and recovery

Send a request from another terminal.

```powershell
curl.exe -i -X POST http://localhost:8080/orders/101/confirm
```

The endpoint returns HTTP `204`. Use the database to check each step separately. The order should be `CONFIRMED`. The outbox should contain a message for `orders` with `orderId` equal to `101`. After CDC sends it, `published` should be `1`. The subscriber should log `Confirmed order 101` and record the message ID in `received_messages`.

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

To check deferred delivery, stop CDC and confirm order `102`. The business change and the outbox row should commit, while the row stays at `published = 0`. Restart CDC with the same configuration and verify that the row changes to `1` and the subscriber logs `Confirmed order 102`. If any stage stalls, follow the [CDC operations guide](cdc-operations.md).
