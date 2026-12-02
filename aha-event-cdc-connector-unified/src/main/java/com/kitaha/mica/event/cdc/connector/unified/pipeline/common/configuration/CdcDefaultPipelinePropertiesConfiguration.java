package com.kitaha.mica.event.cdc.connector.unified.pipeline.common.configuration;

import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.DefaultSourceTableNameResolver;
import com.kitaha.mica.event.cdc.connector.unified.pipeline.common.properties.CdcPipelineProperties;
import com.kitaha.mica.event.cdc.local.common.EventuateConfigurationProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Optional;

@Configuration
public class CdcDefaultPipelinePropertiesConfiguration {
    @Value("${eventuate.database.schema:#{null}}")
    private String eventuateDataBaseSchema;

    @Autowired
    protected EventuateConfigurationProperties eventuateConfigurationProperties;

    @Bean
    public CdcPipelineProperties cdcPipelineProperties(DefaultSourceTableNameResolver sourceTableNameResolver) {
        CdcPipelineProperties cdcPipelineProperties = new CdcPipelineProperties();

        cdcPipelineProperties.setType("default");
        cdcPipelineProperties.setReader(eventuateConfigurationProperties.getReaderName());
        cdcPipelineProperties.setEventuateDatabaseSchema(eventuateDataBaseSchema);
        cdcPipelineProperties.setSourceTableName(Optional
                .ofNullable(eventuateConfigurationProperties.getSourceTableName())
                .orElse(sourceTableNameResolver.resolve("default")));

        return cdcPipelineProperties;
    }
}

