package com.example.resumeanalyzer.config;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import javax.sql.DataSource;

@Configuration
@RequiredArgsConstructor
public class PgVectorConfiguration
{
    private final PgVectorProperties pgVectorProperties;

    @Bean(name = "pgVectorJdbcTemplate")
    @ConditionalOnProperty(prefix = "app.vector-store.pgvector", name = "enabled", havingValue = "true")
    public JdbcTemplate pgVectorJdbcTemplate(DataSource dataSource)
    {
        return new JdbcTemplate(dataSource);
    }

    @Bean(name = "resumeSearchVectorStore")
    @ConditionalOnProperty(prefix = "app.vector-store.pgvector", name = "enabled", havingValue = "true")
    public VectorStore resumeSearchVectorStore(
        JdbcTemplate pgVectorJdbcTemplate,
        EmbeddingModel embeddingModel
    )
    {
        return PgVectorStore.builder(pgVectorJdbcTemplate, embeddingModel)
                            .schemaName(this.pgVectorProperties.getSchema())
                            .vectorTableName(this.pgVectorProperties.getTableName())
                            .dimensions(this.pgVectorProperties.getDimensions())
                            .initializeSchema(this.pgVectorProperties.isInitializeSchema())
                            .removeExistingVectorStoreTable(this.pgVectorProperties.isRemoveExistingVectorStoreTable())
                            .distanceType(PgVectorStore.PgDistanceType.valueOf(this.pgVectorProperties.getDistanceType()))
                            .indexType(PgVectorStore.PgIndexType.valueOf(this.pgVectorProperties.getIndexType()))
                            .maxDocumentBatchSize(this.pgVectorProperties.getMaxDocumentBatchSize())
                            .build();
    }
}
