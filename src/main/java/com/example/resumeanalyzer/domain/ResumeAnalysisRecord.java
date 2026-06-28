package com.example.resumeanalyzer.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "resume_analysis_records")
public class ResumeAnalysisRecord
{
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID           id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resume_document_id", nullable = false)
    private ResumeDocument resumeDocument;
    @Column(nullable = false)
    private String         provider;
    @Column(nullable = false)
    private String         modelName;
    @Lob
    @Column(nullable = false, columnDefinition = "CLOB")
    private String         analysisJson;
    @Column(nullable = false)
    private Integer        overallScore;
    @Column(nullable = false, length = 4000)
    private String         summary;
    @Column(nullable = false, updatable = false)
    private Instant        createdAt;

    @PrePersist
    void onCreate()
    {
        this.createdAt = Instant.now();
    }

    public UUID getId()
    {
        return id;
    }

    public ResumeDocument getResumeDocument()
    {
        return resumeDocument;
    }

    public void setResumeDocument(ResumeDocument resumeDocument)
    {
        this.resumeDocument = resumeDocument;
    }

    public String getProvider()
    {
        return provider;
    }

    public void setProvider(String provider)
    {
        this.provider = provider;
    }

    public String getModelName()
    {
        return modelName;
    }

    public void setModelName(String modelName)
    {
        this.modelName = modelName;
    }

    public String getAnalysisJson()
    {
        return analysisJson;
    }

    public void setAnalysisJson(String analysisJson)
    {
        this.analysisJson = analysisJson;
    }

    public Integer getOverallScore()
    {
        return overallScore;
    }

    public void setOverallScore(Integer overallScore)
    {
        this.overallScore = overallScore;
    }

    public String getSummary()
    {
        return summary;
    }

    public void setSummary(String summary)
    {
        this.summary = summary;
    }

    public Instant getCreatedAt()
    {
        return createdAt;
    }
}
