package com.kitaha.mica.event.common.jdbc.sqldialect;

import com.kitaha.mica.event.common.jdbc.EventuateJdbcStatementExecutor;
import com.kitaha.mica.event.common.jdbc.EventuateSchema;
import org.postgresql.util.PGobject;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.BiFunction;

import static java.util.Arrays.asList;

/**
 * <p>海量数据库在mysql兼容模式下无法执行 (ROUND(EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000))</p>
 * <p>新增海量数据库方言，在profile 包含vastbase时注入</p>
 * <p>保证海量数据库方言order低于postgres</p>
 */
public class VastbaseDialect extends AbstractEventuateSqlDialect {

    private ConcurrentMap<ColumnCacheKey, String> columnTypeCache = new ConcurrentHashMap<>();

    public VastbaseDialect() {
        super(Collections.singleton("org.postgresql.Driver"),
                Collections.unmodifiableSet(new HashSet<>(Collections.singletonList("vastbase"))),
                "ROUND(UNIX_TIMESTAMP(CURTIME(4)::time(4)) * 1000)");
    }

    @Override
    public int getOrder() {
        return Integer.MIN_VALUE;
    }

    @Override
    public String castToJson(String sqlPart,
                             EventuateSchema eventuateSchema,
                             String unqualifiedTable,
                             String column,
                             BiFunction<String, List<Object>, List<Map<String, Object>>> selectCallback) {

        String columnType = getColumnType(eventuateSchema, unqualifiedTable, column, selectCallback);

        return String.format("%s::%s", sqlPart, columnType);
    }

    @Override
    public String jsonColumnToString(Object object,
                                     EventuateSchema eventuateSchema,
                                     String unqualifiedTable,
                                     String column,
                                     EventuateJdbcStatementExecutor eventuateJdbcStatementExecutor) {

        if (object instanceof String) return (String) object;

        if (object instanceof PGobject) {
            PGobject pGobject = (PGobject) object;

            if ("json".equals(pGobject.getType())) {
                return pGobject.getValue();
            }

            throw new IllegalArgumentException(String.format("Unsupported postgres type %s of column %s", pGobject.getType(), column));
        }

        throw new IllegalArgumentException(String.format("Unsupported java type %s for column %s", object.getClass(), column));
    }

    public String getColumnType(EventuateSchema eventuateSchema,
                                String unqualifiedTable,
                                String column,
                                BiFunction<String, List<Object>, List<Map<String, Object>>> selectCallback) {

        return columnTypeCache.computeIfAbsent(
                new ColumnCacheKey(eventuateSchema.getEventuateDatabaseSchema(), unqualifiedTable, column),
                columnCacheKey -> {
                    final String sql =
                            "select data_type " +
                                    "from information_schema.columns " +
                                    "where table_schema = ? and table_name = ? and column_name = ?";

                    List<Object> queryArgs = asList(eventuateSchema.isEmpty() ? "public" : eventuateSchema.getEventuateDatabaseSchema(), unqualifiedTable, column);
                    List<Map<String, Object>> results = selectCallback.apply(sql, queryArgs);
                    if (results.isEmpty())
                        throw new RuntimeException("Could not retrieve metadata for " + queryArgs);
                    return (String) results.get(0).get("data_type");
                });
    }

    @Override
    public String addReturningOfGeneratedIdToSql(String sql, String idColumn) {
        return String.format("%s RETURNING %s", sql, idColumn);
    }
}

