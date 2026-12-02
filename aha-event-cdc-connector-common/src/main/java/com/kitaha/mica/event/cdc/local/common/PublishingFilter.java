package com.kitaha.mica.event.cdc.local.common;

import com.kitaha.mica.event.local.BinlogFileOffset;

public interface PublishingFilter {
    boolean shouldBePublished(BinlogFileOffset sourceBinlogFileOffset, String destinationTopic);
}
