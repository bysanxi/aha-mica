package com.kitaha.mica.event.common.name;

/**
 * @author Yang, X.D.
 * @since 2025/1/7 10:55
 */
public class HyphenatedNameNormalizer implements NameNormalizer {
    @Override
    public String normalizeName(String aggregateType) {
        String regex = "[^a-zA-Z0-9_\\-%|]";
        return aggregateType.replaceAll(regex, "-");
    }

    @Override
    public String normalizeName(Class<?> aggregateType) {
        return normalizeName(aggregateType.getName());
    }
}
