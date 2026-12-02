package com.kitaha.mica.event.cdc.local.common;

public interface CdcProcessingStatusService {
    CdcProcessingStatus getCurrentStatus();
    void saveEndingOffsetOfLastProcessedEvent(long endingOffsetOfLastProcessedEvent);
}
