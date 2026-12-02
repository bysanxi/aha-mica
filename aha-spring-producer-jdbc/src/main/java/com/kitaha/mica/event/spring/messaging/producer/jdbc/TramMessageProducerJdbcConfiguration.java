package com.kitaha.mica.event.spring.messaging.producer.jdbc;

import com.kitaha.mica.event.common.id.IdGenerator;
import com.kitaha.mica.event.common.jdbc.EventuateCommonJdbcOperations;
import com.kitaha.mica.event.common.jdbc.EventuateSchema;
import com.kitaha.mica.event.common.jdbc.OutboxPartitioningSpec;
import com.kitaha.mica.event.messaging.producer.common.MessageProducerImplementation;
import com.kitaha.mica.event.messaging.producer.jdbc.MessageProducerJdbcImpl;
import com.kitaha.mica.spring.event.common.common.jdbc.sqldialect.SqlDialectConfiguration;
import com.kitaha.mica.spring.event.common.id.IdGeneratorConfiguration;
import com.kitaha.mica.spring.event.common.jdbc.EventuateCommonJdbcOperationsConfiguration;
import com.kitaha.mica.spring.messaging.producer.common.TramMessagingCommonProducerConfiguration;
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

