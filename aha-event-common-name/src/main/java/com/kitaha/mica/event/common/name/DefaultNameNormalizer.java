package com.kitaha.mica.event.common.name;

/**
 * @author Yang, X.D.
 * @since 2025/1/7 10:55
 */
public class DefaultNameNormalizer implements NameNormalizer {
    @Override
    public String normalizeName(String aggregateType) {
        return aggregateType;
    }

    @Override
    public String normalizeName(Class<?> aggregateType) {
        return normalizeName(aggregateType.getName());
    }
}
