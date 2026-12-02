package com.kitaha.mica.event.common.name;

public interface NameNormalizer {
    String normalizeName(String aggregateType);
    String normalizeName(Class<?> aggregateType);
}