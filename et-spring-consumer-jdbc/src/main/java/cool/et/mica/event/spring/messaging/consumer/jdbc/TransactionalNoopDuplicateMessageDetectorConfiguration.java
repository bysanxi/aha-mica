package cool.et.mica.event.spring.messaging.consumer.jdbc;

import cool.et.mica.event.common.jdbc.EventuateTransactionTemplate;
import cool.et.mica.event.consumer.common.DuplicateMessageDetector;
import cool.et.mica.event.messaging.consumer.jdbc.TransactionalNoopDuplicateMessageDetector;
import cool.et.mica.spring.event.common.jdbc.EventuateTransactionTemplateConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
@Import(EventuateTransactionTemplateConfiguration.class)
public class TransactionalNoopDuplicateMessageDetectorConfiguration {

    @Bean
    public DuplicateMessageDetector duplicateMessageDetector(EventuateTransactionTemplate eventuateTransactionTemplate) {
        return new TransactionalNoopDuplicateMessageDetector(eventuateTransactionTemplate);
    }
}

