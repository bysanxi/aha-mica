package com.kitaha.mica.spring.event.common.name;

import org.springframework.beans.factory.annotation.Value;

/**
 * @author Yang, X.D.
 * @since 2025/1/7 13:25
 */
public class NameNormalizerConfigurationProperties {
    @Value("${eventuate.name.normalizer:#{false}}")
    private boolean normalizer;

    public boolean normalizer() {
        return normalizer;
    }
}
