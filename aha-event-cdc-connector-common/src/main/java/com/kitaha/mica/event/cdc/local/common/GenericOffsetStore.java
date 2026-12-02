package com.kitaha.mica.event.cdc.local.common;

public interface GenericOffsetStore<OFFSET> {
    void save(OFFSET offset);
}
