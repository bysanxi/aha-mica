package cool.et.mica.spring.event.common.name;

import cool.et.mica.event.common.name.DefaultNameNormalizer;
import cool.et.mica.event.common.name.HyphenatedNameNormalizer;
import cool.et.mica.event.common.name.NameNormalizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NameNormalizerConfiguration {

    @Bean
    public NameNormalizerConfigurationProperties nameNormalizerConfigurationProperties() {
        return new NameNormalizerConfigurationProperties();
    }

    @Bean
    public NameNormalizer nameNormalizer(NameNormalizerConfigurationProperties nameNormalizerConfigurationProperties) {
        if (nameNormalizerConfigurationProperties.normalizer()) {
            return new HyphenatedNameNormalizer();
        } else {
            return new DefaultNameNormalizer();
        }
    }
}
