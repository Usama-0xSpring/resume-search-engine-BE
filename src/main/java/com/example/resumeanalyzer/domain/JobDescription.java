package com.example.resumeanalyzer.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "job_descriptions")
public class JobDescription
{
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID    id;
    @Column(nullable = false)
    private String  title;
    @Lob
    @Column(nullable = false, columnDefinition = "CLOB")
    private String  descriptionText;
    @Lob
    @Column(columnDefinition = "CLOB")
    private String  requiredSkillsText;
    @Column(nullable = false)
    private String  sourceType;
    @Lob
    @Column(columnDefinition = "CLOB")
    private String  embeddingJson;
    @Column
    private String  embeddingProvider;
    @Column
    private String  embeddingModelName;
    @Column
    private Instant embeddingUpdatedAt;
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @Column(nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate()
    {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate()
    {
        this.updatedAt = Instant.now();
    }

    public UUID getId()
    {
        return id;
    }

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public String getDescriptionText()
    {
        return descriptionText;
    }

    public void setDescriptionText(String descriptionText)
    {
        this.descriptionText = descriptionText;
    }

    public String getRequiredSkillsText()
    {
        return requiredSkillsText;
    }

    public void setRequiredSkillsText(String requiredSkillsText)
    {
        this.requiredSkillsText = requiredSkillsText;
    }

    public String getSourceType()
    {
        return sourceType;
    }

    public void setSourceType(String sourceType)
    {
        this.sourceType = sourceType;
    }

    public String getEmbeddingJson()
    {
        return embeddingJson;
    }

    public void setEmbeddingJson(String embeddingJson)
    {
        this.embeddingJson = embeddingJson;
    }

    public String getEmbeddingProvider()
    {
        return embeddingProvider;
    }

    public void setEmbeddingProvider(String embeddingProvider)
    {
        this.embeddingProvider = embeddingProvider;
    }

    public String getEmbeddingModelName()
    {
        return embeddingModelName;
    }

    public void setEmbeddingModelName(String embeddingModelName)
    {
        this.embeddingModelName = embeddingModelName;
    }

    public Instant getEmbeddingUpdatedAt()
    {
        return embeddingUpdatedAt;
    }

    public void setEmbeddingUpdatedAt(Instant embeddingUpdatedAt)
    {
        this.embeddingUpdatedAt = embeddingUpdatedAt;
    }

    public Instant getCreatedAt()
    {
        return createdAt;
    }

    public Instant getUpdatedAt()
    {
        return updatedAt;
    }
}

