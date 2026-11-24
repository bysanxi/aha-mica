package cool.et.mica.event.cdc.local.common;

import cool.et.mica.event.local.BinlogFileOffset;

public interface PublishingFilter {
    boolean shouldBePublished(BinlogFileOffset sourceBinlogFileOffset, String destinationTopic);
}
