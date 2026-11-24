package cool.et.mica.event.cdc.connector.configuration;

import cool.et.mica.event.cdc.connector.EventuateTramChannelProperties;
import cool.et.mica.event.cdc.connector.JdbcOffsetStore;
import cool.et.mica.event.cdc.connector.configuration.condition.ActiveMQOrRabbitMQOrRedisCondition;
import cool.et.mica.event.cdc.connector.unified.pipeline.dblog.common.factory.OffsetStoreFactory;
import cool.et.mica.event.cdc.connector.unified.pipeline.dblog.mysqlbinlog.factory.DebeziumOffsetStoreFactory;
import cool.et.mica.event.cdc.local.mysql.binlog.DebeziumBinlogOffsetKafkaStore;
import cool.et.mica.event.local.BinlogFileOffset;
import cool.et.mica.spring.event.common.common.jdbc.sqldialect.SqlDialectConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Optional;

@Configuration
@Import({SqlDialectConfiguration.class,
        CommonMessageTableChangesToDestinationsConfiguration.class,
        ZookeeperConfiguration.class,
        KafkaMessageTableChangesToDestinationsConfiguration.class,
        ActiveMQMessageTableChangesToDestinationsConfiguration.class,
        RabbitMQMessageTableChangesToDestinationsConfiguration.class,
        RedisMessageTableChangesToDestinationsConfiguration.class,
        RocketMQMessageTableChangesToDestinationsConfiguration.class})
@EnableConfigurationProperties(EventuateTramChannelProperties.class)
public class MessageTableChangesToDestinationsConfiguration {

    @Bean
    @Conditional(ActiveMQOrRabbitMQOrRedisCondition.class)
    public DebeziumOffsetStoreFactory emptyDebeziumOffsetStoreFactory() {

        return () ->
                new DebeziumBinlogOffsetKafkaStore(null, null) {
                    @Override
                    public Optional<BinlogFileOffset> getLastBinlogFileOffset() {
                        return Optional.empty();
                    }
                };
    }

    @Bean
    @Conditional(ActiveMQOrRabbitMQOrRedisCondition.class)
    public OffsetStoreFactory postgresWalJdbcOffsetStoreFactory() {

        return (roperties, dataSource, eventuateSchema, clientName) ->
                new JdbcOffsetStore(clientName, new JdbcTemplate(dataSource), eventuateSchema);

    }
}

