package com.example.resumeanalyzer.config;

import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.vector-store.pgvector")
public class PgVectorProperties
{
    private boolean enabled = false;
    private String  schema = "public";
    private String  tableName = "resume_search_vectors";
    private boolean initializeSchema = true;
    private boolean removeExistingVectorStoreTable = false;
    private String  distanceType = "COSINE_DISTANCE";
    private String  indexType = "HNSW";
    @Min(1)
    private int     dimensions = 768;
    @Min(1)
    private int     maxDocumentBatchSize = 1000;
}
