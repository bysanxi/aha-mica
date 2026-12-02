# Aha Mica 项目命名规则

适用于仓库自有 Maven 模块、Java 代码、Spring 集成和 CDC 服务配置。新增模块时，先确定它提供的能力和交付形式，再选择名称。

## 项目标识与 Maven 坐标

- 项目展示名用 `Aha Mica`，仓库目录和根聚合工程的 `artifactId` 用 `aha-mica`。
- 自有 Maven 构件统一使用 `groupId` `com.kitaha.mica`。根聚合工程和版本管理使用 `com.kitaha.mica:aha-mica`，事件核心库使用 `com.kitaha.mica:aha-event`。

## Maven 模块

- 模块目录名与 `artifactId` 相同。模块名以 `aha-` 开头，由小写英文和连字符组成。嵌套模块也按此约定命名，例如 `aha-messaging-kafka/aha-messaging-kafka-common`。
- 事件核心、发布订阅和 CDC 组件沿用 `aha-event-*`，例如 `aha-event-consumer-kafka`、`aha-event-cdc-connector-mysql-binlog`。中间件适配模块沿用 `aha-messaging-<中间件>`，例如 `aha-messaging-kafka`。适配器的子模块在其后接实际职责，例如 `aha-messaging-kafka-producer`。
- Spring 集成组件沿用 `aha-spring-*`。面向业务应用的接入依赖使用 `-starter`，例如 `aha-spring-event-publisher-starter`。独立自动配置模块使用 `-autoconfigure`，例如 `aha-event-cdc-connector-autoconfigure`。

## Java 包

- 自有源码和测试使用 `com.kitaha.mica` 根包，目录层级与 `package` 声明逐段对应。新增类沿用所属模块的包结构。
- 事件核心和 CDC 代码使用 `com.kitaha.mica.event` 下的包，Spring 集成和 SQL 支持沿用 `com.kitaha.mica` 下所属模块的包结构，中间件实现沿用 `com.kitaha.mica.messaging.<中间件>` 下的包，共用的中间件代码放在 `com.kitaha.mica.messaging.common`。

## CDC 服务与配置

- 默认数据库名使用 `aha_mica`。
- 可运行服务模块使用 `-service` 后缀，当前 CDC 服务为 `aha-event-cdc-service`。设置 `spring.application.name` 时，使用服务模块的 `artifactId`。
- CDC 的可执行 JAR 使用 `exec` 分类器，例如 `aha-event-cdc-service-1.0.0-exec.jar`。普通 JAR 用于 Maven 依赖。
- CDC 配置示例按传输方式命名，例如 `examples/cdc/application-redis.properties` 和 `examples/cdc/application-kafka.properties`。

## 重命名时核对

1. 改模块或 Maven 坐标时，同步核对模块目录、`artifactId`、`groupId`、聚合 POM 的 `<module>` 路径、父 POM、依赖管理和调用方依赖，更新 README 中的接入示例及脚本中的路径和 JAR 文件名。
2. 改 Java 包时，同步移动源码和测试目录，更新 `import`、配置中的全限定类名和 `META-INF/spring/` 下的自动配置清单。SBE 生成类的 Java 包由 `sbe.target.namespace` 指定。改这个包时更新参数，使用仓库中的 SBE schema 重新生成并核对 `package` 声明。参见 [SBE 生成脚本](../../build/sbeTool.bat)和 [SBE schema](../../aha-messaging-kafka/aha-messaging-kafka-common/src/main/resources/sbe-schema.xml)。
3. 默认事件类型使用业务事件类的全限定名。修改业务事件类名、聚合类型、订阅 ID、Topic、数据库 schema 或配置键时，核对生产端、订阅端及已有部署的引用。涉及历史消息时，验证消息仍能匹配对应订阅。参见[默认事件名称映射](../../aha-event/src/main/java/com/kitaha/mica/event/common/DefaultDomainEventNameMapping.java)。
4. 涉及 Maven 坐标、模块或源码重命名时，用 JDK 21 从根目录运行 `mvn clean package`，核对受影响构件的 Maven 坐标、JAR 文件名和接入方式。
