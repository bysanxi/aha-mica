package cool.et.mica.spring.event.common.id;

import cool.et.mica.event.common.id.IdGenerator;
import cool.et.mica.event.common.id.ApplicationIdGenerator;
import cool.et.mica.event.common.id.DatabaseIdGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;

@Configuration
public class IdGeneratorConfiguration {

    @Bean
    @Conditional(ApplicationIdGeneratorCondition.class)
    public IdGenerator applicationIdGenerator() {
        return new ApplicationIdGenerator();
    }

    @Bean
    @ConditionalOnProperty(name = "eventuate.outbox.id")
    public IdGenerator databaseIdGenerator(@Value("${eventuate.outbox.id:#{null}}") long id) {
        return new DatabaseIdGenerator(id);
    }
}
