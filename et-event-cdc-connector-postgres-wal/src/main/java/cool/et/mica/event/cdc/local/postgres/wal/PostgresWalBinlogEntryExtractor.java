package cool.et.mica.event.cdc.local.postgres.wal;

import cool.et.mica.event.cdc.local.common.BinlogEntry;
import cool.et.mica.event.local.BinlogFileOffset;

import java.util.Arrays;
import java.util.List;

public class PostgresWalBinlogEntryExtractor {

  public BinlogEntry extract(PostgresWalChange postgresWalChange) {
    List<String> columns = Arrays.asList(postgresWalChange.getColumnnames());
    List<String> values = Arrays.asList(postgresWalChange.getColumnvalues());

    return new BinlogEntry() {
      @Override
      public Object getColumn(String name) {
        return values.get(columns.indexOf(name));
      }

      @Override
      public BinlogFileOffset getBinlogFileOffset() {
        return null;
      }
    };
  }
}
