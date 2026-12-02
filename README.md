# Aha Mica

English | [简体中文](README.zh-CN.md)

Aha Mica provides transactional messaging and domain events for Java and Spring Boot services. When a service commits a database update and then sends a message, it can fail between those two steps. Downstream services may never learn about the change, even though the original update succeeded.

Aha Mica uses the transactional outbox pattern to record the business update and its outgoing message in the same local database transaction. After commit, a standalone change data capture (CDC) service forwards the message to a broker. Subscribers can use JDBC deduplication to commit their local database updates and deduplication records in the same transaction.

Applications can send and receive messages over named channels or publish and subscribe to domain events by aggregate type. For example, an order service publishes an order confirmation event, a fulfillment service schedules shipment, and a query service updates its order view. Each service owns its data and processes the event in its own transaction.

## Documentation

- Understand transaction boundaries, domain events, CDC, and consumer deduplication. [Transactional messaging design](docs/design/transactional-messaging.md)
- Run the order example and verify outbox, CDC, and subscriber behavior. [Local walkthrough](docs/deployment/local-smoke-test.md)
- Choose Maven dependencies, send and receive messages, and customize message processing. [Spring Boot integration](docs/design/spring-integration.md)
- Deploy CDC, select a broker, and configure multiple pipelines. [CDC deployment guide](docs/deployment/cdc.md)
- Look up default settings, reader fields, and pipeline properties. [CDC configuration reference](docs/deployment/cdc-reference.md)
- Verify delivery and manage offsets, metrics, and retention. [CDC operations](docs/deployment/cdc-operations.md)

## How it works

```mermaid
flowchart LR
    P["Publisher"] -->|"Same database transaction"| DB["Business data + message table"]
    DB -->|"Read committed messages"| C["CDC service"]
    C -->|"Forward messages"| MQ["Message broker"]
    MQ -->|"Deliver events"| S["Subscriber"]
```

1. The publisher updates its business tables and writes outgoing messages to the `message` table through JDBC in the same local transaction. A rollback undoes both writes.
2. The change data capture (CDC) service reads committed messages and forwards them to the broker. The default setup polls MySQL and sends to Redis Streams. Readers are also available for the MySQL binary log and PostgreSQL write-ahead log (WAL).
3. The subscriber dispatches messages by aggregate type and event type. A message can be delivered more than once. With JDBC deduplication, Aha Mica records the subscriber ID and message ID in `received_messages`. The handler's database writes can share that transaction. External calls need their own idempotency safeguards.

Use `DomainEventPublisher` and `DomainEventDispatcher` for domain events. Use `MessageProducer` and `MessageConsumer` to send and receive messages directly.

## Build and run CDC

### Build

The `aha-mica` repository builds independently using JDK 21, Maven, and Spring Boot 4.0.3. Its BOM coordinate is `com.kitaha.mica:aha-mica:1.0.0`.

Run these commands from the repository root.

```sh
mvn -version
mvn clean install
```

Check that Maven reports JDK 21. The `install` phase puts the parent POM and modules into your local Maven repository so your applications can resolve them.

When upgrading an existing application, update its Maven coordinates and Java imports to the names shown here. CDC now uses the application name `aha-event-cdc-service`. The default database is `aha_mica`. If an existing deployment moves to a different database, migrate its outbox, deduplication records, and CDC offsets before switching.

### Run the MySQL and Redis example

1. Set up a MySQL instance and a Redis instance with Streams support. Create the development database with `` CREATE DATABASE `aha_mica` `` and run the schema script in that database. The script's `message` table expects application-generated message IDs. [MySQL schema script](db/mysql/schema.sql)
2. Configure the database and Redis connections in PowerShell. By default CDC connects to MySQL and Redis on localhost. The CDC database user needs read and update access to the outbox table.

```powershell
$env:EVENT_DB_USER = 'eventuate'
$env:EVENT_DB_PASSWORD = 'YOUR_DB_PASSWORD'
$env:EVENT_REDIS_SERVERS = 'localhost:6379'
java -jar aha-event-cdc-service/target/aha-event-cdc-service-1.0.0-exec.jar
```

`EVENT_DB_SCHEMA` sets the database name, and `EVENT_DB_URL` overrides the full JDBC URL. Set `EVENT_REDIS_PASSWORD` if Redis requires authentication. The default profiles are `Redis,EventuatePolling`. Check service health at `http://localhost:7000/actuator/health`. [Default CDC configuration](aha-event-cdc-service/src/main/resources/application.properties)

## Use Aha Mica in a Spring Boot application

This example uses the MySQL and Redis Streams instances set up above. Put the applicable connection settings in your application's `application.properties`.

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/aha_mica?serverTimezone=UTC
spring.datasource.username=eventuate
spring.datasource.password=${EVENT_DB_PASSWORD}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

eventuate.database.schema=aha_mica
eventuate.redis.servers=localhost:6379
eventuate.redis.partitions=2
```

The subscriber and CDC must use the same Redis instance and partition count. If Redis requires authentication, set `eventuate.redis.password` in the application as well. The publisher and CDC must point to the same outbox schema. The schema used for JDBC deduplication must contain the `received_messages` table.

### Add the Maven dependencies

Import Aha Mica's dependency management and add the following dependencies to your application's POM.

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

These dependencies let one application publish and subscribe. For a publish-only application, use `aha-spring-event-publisher-starter` with `aha-spring-producer-jdbc` and import the JDBC publisher with `@Import(TramMessageProducerJdbcConfiguration.class)`.

### Publish a domain event

Define an order confirmation event that implements `DomainEvent`. Share this definition between the publisher and subscriber. By default, Aha Mica uses the fully qualified class name as the event type.

```java
package example.orders.events;

import com.kitaha.mica.event.common.DomainEvent;

public record OrderConfirmed(long orderId) implements DomainEvent {
}
```

Update the order and publish the event within a Spring-managed transaction. The example assumes an existing `orders` table and an order waiting for confirmation. The business write and the outbox write must use the same data source and transaction manager.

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

### Subscribe to a domain event

Import the Redis transport configuration and register a `DomainEventDispatcher` bean. You can deploy the publisher and subscriber together or as separate applications.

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

Both sides use `orders` as the aggregate type. `fulfillment-orders` is the subscription ID for this handler. Keep it stable across deployments and restarts. Before moving an event class in an existing application, check which event and aggregate types are stored in historical messages.

### Verify delivery

Call `OrderService.confirm(orderId)` for a development order in the `PENDING` state. Once the transaction commits, look for a row in `message` with `orders` as its destination. After CDC successfully forwards it, polling sets `published` to `1` and the subscriber logs the order ID when it handles the event.

## Main modules

- `aha-event` provides the domain event API and the publishing and subscription implementations. [`aha-event`](aha-event/)
- `aha-spring-event-starter` brings in the Spring Boot event publisher and subscriber starters. [`aha-spring-event-starter`](aha-spring-event-starter/)
- `aha-event-cdc-service` runs as a standalone CDC service. [`aha-event-cdc-service`](aha-event-cdc-service/)
- The `aha-messaging-*` modules implement broker adapters. The `aha-event-jdbc-*` modules wire the JDBC publisher and the selected transport into the application.

CDC can use Redis, Kafka, RabbitMQ, ActiveMQ, or RocketMQ. The BESMQ modules retain their interfaces and currently return an unsupported-operation error for transport calls. [CDC deployment and configuration](docs/deployment/cdc.md)

## License

Aha Mica is licensed under the [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0) (Apache-2.0).

<details>
<summary>Full license text</summary>

```text

                                 Apache License
                           Version 2.0, January 2004
                        http://www.apache.org/licenses/

   TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION

   1. Definitions.

      "License" shall mean the terms and conditions for use, reproduction,
      and distribution as defined by Sections 1 through 9 of this document.

      "Licensor" shall mean the copyright owner or entity authorized by
      the copyright owner that is granting the License.

      "Legal Entity" shall mean the union of the acting entity and all
      other entities that control, are controlled by, or are under common
      control with that entity. For the purposes of this definition,
      "control" means (i) the power, direct or indirect, to cause the
      direction or management of such entity, whether by contract or
      otherwise, or (ii) ownership of fifty percent (50%) or more of the
      outstanding shares, or (iii) beneficial ownership of such entity.

      "You" (or "Your") shall mean an individual or Legal Entity
      exercising permissions granted by this License.

      "Source" form shall mean the preferred form for making modifications,
      including but not limited to software source code, documentation
      source, and configuration files.

      "Object" form shall mean any form resulting from mechanical
      transformation or translation of a Source form, including but
      not limited to compiled object code, generated documentation,
      and conversions to other media types.

      "Work" shall mean the work of authorship, whether in Source or
      Object form, made available under the License, as indicated by a
      copyright notice that is included in or attached to the work
      (an example is provided in the Appendix below).

      "Derivative Works" shall mean any work, whether in Source or Object
      form, that is based on (or derived from) the Work and for which the
      editorial revisions, annotations, elaborations, or other modifications
      represent, as a whole, an original work of authorship. For the purposes
      of this License, Derivative Works shall not include works that remain
      separable from, or merely link (or bind by name) to the interfaces of,
      the Work and Derivative Works thereof.

      "Contribution" shall mean any work of authorship, including
      the original version of the Work and any modifications or additions
      to that Work or Derivative Works thereof, that is intentionally
      submitted to Licensor for inclusion in the Work by the copyright owner
      or by an individual or Legal Entity authorized to submit on behalf of
      the copyright owner. For the purposes of this definition, "submitted"
      means any form of electronic, verbal, or written communication sent
      to the Licensor or its representatives, including but not limited to
      communication on electronic mailing lists, source code control systems,
      and issue tracking systems that are managed by, or on behalf of, the
      Licensor for the purpose of discussing and improving the Work, but
      excluding communication that is conspicuously marked or otherwise
      designated in writing by the copyright owner as "Not a Contribution."

      "Contributor" shall mean Licensor and any individual or Legal Entity
      on behalf of whom a Contribution has been received by Licensor and
      subsequently incorporated within the Work.

   2. Grant of Copyright License. Subject to the terms and conditions of
      this License, each Contributor hereby grants to You a perpetual,
      worldwide, non-exclusive, no-charge, royalty-free, irrevocable
      copyright license to reproduce, prepare Derivative Works of,
      publicly display, publicly perform, sublicense, and distribute the
      Work and such Derivative Works in Source or Object form.

   3. Grant of Patent License. Subject to the terms and conditions of
      this License, each Contributor hereby grants to You a perpetual,
      worldwide, non-exclusive, no-charge, royalty-free, irrevocable
      (except as stated in this section) patent license to make, have made,
      use, offer to sell, sell, import, and otherwise transfer the Work,
      where such license applies only to those patent claims licensable
      by such Contributor that are necessarily infringed by their
      Contribution(s) alone or by combination of their Contribution(s)
      with the Work to which such Contribution(s) was submitted. If You
      institute patent litigation against any entity (including a
      cross-claim or counterclaim in a lawsuit) alleging that the Work
      or a Contribution incorporated within the Work constitutes direct
      or contributory patent infringement, then any patent licenses
      granted to You under this License for that Work shall terminate
      as of the date such litigation is filed.

   4. Redistribution. You may reproduce and distribute copies of the
      Work or Derivative Works thereof in any medium, with or without
      modifications, and in Source or Object form, provided that You
      meet the following conditions:

      (a) You must give any other recipients of the Work or
          Derivative Works a copy of this License; and

      (b) You must cause any modified files to carry prominent notices
          stating that You changed the files; and

      (c) You must retain, in the Source form of any Derivative Works
          that You distribute, all copyright, patent, trademark, and
          attribution notices from the Source form of the Work,
          excluding those notices that do not pertain to any part of
          the Derivative Works; and

      (d) If the Work includes a "NOTICE" text file as part of its
          distribution, then any Derivative Works that You distribute must
          include a readable copy of the attribution notices contained
          within such NOTICE file, excluding those notices that do not
          pertain to any part of the Derivative Works, in at least one
          of the following places: within a NOTICE text file distributed
          as part of the Derivative Works; within the Source form or
          documentation, if provided along with the Derivative Works; or,
          within a display generated by the Derivative Works, if and
          wherever such third-party notices normally appear. The contents
          of the NOTICE file are for informational purposes only and
          do not modify the License. You may add Your own attribution
          notices within Derivative Works that You distribute, alongside
          or as an addendum to the NOTICE text from the Work, provided
          that such additional attribution notices cannot be construed
          as modifying the License.

      You may add Your own copyright statement to Your modifications and
      may provide additional or different license terms and conditions
      for use, reproduction, or distribution of Your modifications, or
      for any such Derivative Works as a whole, provided Your use,
      reproduction, and distribution of the Work otherwise complies with
      the conditions stated in this License.

   5. Submission of Contributions. Unless You explicitly state otherwise,
      any Contribution intentionally submitted for inclusion in the Work
      by You to the Licensor shall be under the terms and conditions of
      this License, without any additional terms or conditions.
      Notwithstanding the above, nothing herein shall supersede or modify
      the terms of any separate license agreement you may have executed
      with Licensor regarding such Contributions.

   6. Trademarks. This License does not grant permission to use the trade
      names, trademarks, service marks, or product names of the Licensor,
      except as required for reasonable and customary use in describing the
      origin of the Work and reproducing the content of the NOTICE file.

   7. Disclaimer of Warranty. Unless required by applicable law or
      agreed to in writing, Licensor provides the Work (and each
      Contributor provides its Contributions) on an "AS IS" BASIS,
      WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or
      implied, including, without limitation, any warranties or conditions
      of TITLE, NON-INFRINGEMENT, MERCHANTABILITY, or FITNESS FOR A
      PARTICULAR PURPOSE. You are solely responsible for determining the
      appropriateness of using or redistributing the Work and assume any
      risks associated with Your exercise of permissions under this License.

   8. Limitation of Liability. In no event and under no legal theory,
      whether in tort (including negligence), contract, or otherwise,
      unless required by applicable law (such as deliberate and grossly
      negligent acts) or agreed to in writing, shall any Contributor be
      liable to You for damages, including any direct, indirect, special,
      incidental, or consequential damages of any character arising as a
      result of this License or out of the use or inability to use the
      Work (including but not limited to damages for loss of goodwill,
      work stoppage, computer failure or malfunction, or any and all
      other commercial damages or losses), even if such Contributor
      has been advised of the possibility of such damages.

   9. Accepting Warranty or Additional Liability. While redistributing
      the Work or Derivative Works thereof, You may choose to offer,
      and charge a fee for, acceptance of support, warranty, indemnity,
      or other liability obligations and/or rights consistent with this
      License. However, in accepting such obligations, You may act only
      on Your own behalf and on Your sole responsibility, not on behalf
      of any other Contributor, and only if You agree to indemnify,
      defend, and hold each Contributor harmless for any liability
      incurred by, or claims asserted against, such Contributor by reason
      of your accepting any such warranty or additional liability.

   END OF TERMS AND CONDITIONS

   APPENDIX: How to apply the Apache License to your work.

      To apply the Apache License to your work, attach the following
      boilerplate notice, with the fields enclosed by brackets "[]"
      replaced with your own identifying information. (Don't include
      the brackets!)  The text should be enclosed in the appropriate
      comment syntax for the file format. We also recommend that a
      file or class name and description of purpose be included on the
      same "printed page" as the copyright notice for easier
      identification within third-party archives.

   Copyright [yyyy] [name of copyright owner]

   Licensed under the Apache License, Version 2.0 (the "License");
   you may not use this file except in compliance with the License.
   You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

   Unless required by applicable law or agreed to in writing, software
   distributed under the License is distributed on an "AS IS" BASIS,
   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
   See the License for the specific language governing permissions and
   limitations under the License.
```

</details>
