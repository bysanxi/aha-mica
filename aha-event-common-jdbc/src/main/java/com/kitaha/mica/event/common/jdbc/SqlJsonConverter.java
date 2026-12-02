package com.kitaha.mica.event.common.jdbc;

public interface SqlJsonConverter {
    String convert(EventuateSchema schema, String column);
}
