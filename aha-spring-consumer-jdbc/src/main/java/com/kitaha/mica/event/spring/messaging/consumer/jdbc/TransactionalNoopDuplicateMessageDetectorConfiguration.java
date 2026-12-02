package com.kitaha.mica.event.spring.messaging.consumer.jdbc;

import com.kitaha.mica.event.common.jdbc.EventuateTransactionTemplate;
import com.kitaha.mica.event.consumer.common.DuplicateMessageDetector;
import com.kitaha.mica.event.messaging.consumer.jdbc.TransactionalNoopDuplicateMessageDetector;
import com.kitaha.mica.spring.event.common.jdbc.EventuateTransactionTemplateConfiguration;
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

