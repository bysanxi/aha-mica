package cool.et.mica.event.cdc.local.db.log.common;

import cool.et.mica.event.cdc.local.common.GenericOffsetStore;
import cool.et.mica.event.local.BinlogFileOffset;

import java.util.Optional;

public interface OffsetStore extends GenericOffsetStore<BinlogFileOffset> {
    Optional<BinlogFileOffset> getLastBinlogFileOffset();
    void save(BinlogFileOffset binlogFileOffset);
}
