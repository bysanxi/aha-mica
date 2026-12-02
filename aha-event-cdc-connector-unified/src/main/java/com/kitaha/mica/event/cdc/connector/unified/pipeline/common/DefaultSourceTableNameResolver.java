package com.kitaha.mica.event.cdc.connector.unified.pipeline.common;

public interface DefaultSourceTableNameResolver {
    String resolve(String pipelineType);
}
