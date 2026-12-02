package com.kitaha.mica.event.common.jdbc.sqldialect;

import com.kitaha.mica.event.common.jdbc.EventuateJdbcStatementExecutor;
import com.kitaha.mica.event.common.jdbc.EventuateSchema;

import java.sql.Clob;
import java.sql.SQLException;
import java.util.Collections;

public class DamengDialect extends AbstractEventuateSqlDialect {

    public DamengDialect() {
        super(Collections.singleton("dm.jdbc.driver.DmDriver"),
                Collections.singleton("dameng"),
                "TIMESTAMPDIFF(MICROSECOND, '1970-01-01 00:00:00', CURRENT_TIMESTAMP) / 1000");
    }

    @Override
    public String jsonColumnToString(Object object,
                                     EventuateSchema eventuateSchema,
                                     String unqualifiedTable,
                                     String column,
                                     EventuateJdbcStatementExecutor eventuateJdbcStatementExecutor) {

        if (object instanceof String) return (String) object;

        if (object instanceof Clob clob) {
            try {
                return clob.getSubString(1, (int) clob.length());
            } catch (SQLException e) {
                throw new IllegalArgumentException(String.format("Unsupported dameng type %s of column %s", "clob", column));
            }
        }

        throw new IllegalArgumentException(String.format("Unsupported java type %s for column %s", object.getClass(), column));
    }
}
