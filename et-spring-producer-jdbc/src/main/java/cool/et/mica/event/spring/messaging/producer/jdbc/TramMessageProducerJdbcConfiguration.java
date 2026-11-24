package cool.et.mica.event.spring.messaging.producer.jdbc;

import cool.et.mica.event.common.id.IdGenerator;
import cool.et.mica.event.common.jdbc.EventuateCommonJdbcOperations;
import cool.et.mica.event.common.jdbc.EventuateSchema;
import cool.et.mica.event.common.jdbc.OutboxPartitioningSpec;
import cool.et.mica.event.messaging.producer.common.MessageProducerImplementation;
import cool.et.mica.event.messaging.producer.jdbc.MessageProducerJdbcImpl;
import cool.et.mica.spring.event.common.common.jdbc.sqldialect.SqlDialectConfiguration;
import cool.et.mica.spring.event.common.id.IdGeneratorConfiguration;
import cool.et.mica.spring.event.common.jdbc.EventuateCommonJdbcOperationsConfiguration;
import cool.et.mica.spring.messaging.producer.common.TramMessagingCommonProducerConfiguration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({SqlDialectConfiguration.class,
        TramMessagingCommonProducerConfiguration.class,
        EventuateCommonJdbcOperationsConfiguration.class,
        IdGeneratorConfiguration.class})
public class TramMessageProducerJdbcConfiguration {

    @Bean
    public OutboxPartitioningSpec outboxPartitioningSpec(@Value("${eventuate.tram.outbox.partitioning.outbox.tables:#{null}}") Integer outboxTables,
                                                         @Value("${eventuate.tram.outbox.partitioning.message.partitions:#{null}}")Integer outboxTablePartitions) {
        return new OutboxPartitioningSpec(outboxTables, outboxTablePartitions);
    }

    @Bean
    @ConditionalOnMissingBean(MessageProducerImplementation.class)
    public MessageProducerImplementation messageProducerImplementation(EventuateCommonJdbcOperations eventuateCommonJdbcOperations,
                                                                       IdGenerator idGenerator,
                                                                       EventuateSchema eventuateSchema) {
        return new MessageProducerJdbcImpl(eventuateCommonJdbcOperations,
                idGenerator,
                eventuateSchema);
    }
}

