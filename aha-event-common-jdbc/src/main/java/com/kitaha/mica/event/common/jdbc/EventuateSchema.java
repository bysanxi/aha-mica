package com.kitaha.mica.event.common.jdbc;

import org.apache.commons.lang3.StringUtils;

import java.util.function.Supplier;
import java.util.regex.Pattern;

public class EventuateSchema {
    public static final String DEFAULT_SCHEMA = "aha_mica";
    public static final String EMPTY_SCHEMA = "none";

    private static final Pattern HYPHENATED_SCHEMA = Pattern.compile("[A-Za-z0-9_]+(?:-[A-Za-z0-9_]+)+");

    private final String eventuateDatabaseSchema;

    public EventuateSchema() {
        eventuateDatabaseSchema = DEFAULT_SCHEMA;
    }

    public EventuateSchema(String eventuateDatabaseSchema) {
        this.eventuateDatabaseSchema = StringUtils.isEmpty(eventuateDatabaseSchema) ? DEFAULT_SCHEMA : eventuateDatabaseSchema;
    }

    public String getEventuateDatabaseSchema() {
        return eventuateDatabaseSchema;
    }

    public boolean isEmpty() {
        return EMPTY_SCHEMA.equals(eventuateDatabaseSchema);
    }

    public boolean isDefault() {
        return DEFAULT_SCHEMA.equals(eventuateDatabaseSchema);
    }

    public String qualifyTable(String table) {
        return qualifyTable(table, () -> "`");
    }

    public String qualifyTable(String table, Supplier<String> identifierQuote) {
        if (isEmpty()) return table;

        String schema = eventuateDatabaseSchema;
        if (HYPHENATED_SCHEMA.matcher(schema).matches()) {
            String quote = identifierQuote.get();
            schema = quote + schema + quote;
        }

        return schema + "." + table;
    }
}
