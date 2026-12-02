package com.kitaha.mica.event.cdc.connector.unified.pipeline.common;

import com.kitaha.mica.event.cdc.local.common.CdcDataPublisher;
import com.kitaha.mica.event.local.BinLogEvent;

public class CdcPipeline<EVENT extends BinLogEvent> {
    private CdcDataPublisher<EVENT> cdcDataPublisher;

    public CdcPipeline(CdcDataPublisher<EVENT> cdcDataPublisher) {
        this.cdcDataPublisher = cdcDataPublisher;
    }

    public void start() {
        cdcDataPublisher.start();
    }

    public void stop() {
        cdcDataPublisher.stop();
    }
}