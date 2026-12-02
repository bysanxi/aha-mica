package com.kitaha.mica.event.cdc.local.db.log.common;

import com.kitaha.mica.event.cdc.local.common.GenericOffsetStore;
import com.kitaha.mica.event.local.BinlogFileOffset;

import java.util.Optional;

public interface OffsetStore extends GenericOffsetStore<BinlogFileOffset> {
    Optional<BinlogFileOffset> getLastBinlogFileOffset();
    void save(BinlogFileOffset binlogFileOffset);
}
