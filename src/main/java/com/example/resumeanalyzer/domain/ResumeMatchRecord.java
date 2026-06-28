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
@Table(name = "resume_match_records")
public class ResumeMatchRecord
{
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID           id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resume_document_id", nullable = false)
    private ResumeDocument resumeDocument;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_description_id", nullable = false)
    private JobDescription jobDescription;
    @Column(nullable = false)
    private Double         semanticScore;
    @Column(nullable = false)
    private Double         llmScore;
    @Column(nullable = false)
    private Double         finalScore;
    @Lob
    @Column(nullable = false, columnDefinition = "CLOB")
    private String         matchedSkillsJson;
    @Lob
    @Column(nullable = false, columnDefinition = "CLOB")
    private String         missingSkillsJson;
    @Lob
    @Column(nullable = false, columnDefinition = "CLOB")
    private String         strengthsJson;
    @Lob
    @Column(nullable = false, columnDefinition = "CLOB")
    private String         weaknessesJson;
    @Column(nullable = false, length = 4000)
    private String         summary;
    @Lob
    @Column(nullable = false, columnDefinition = "CLOB")
    private String         explanation;
    @Column(nullable = false)
    private String         provider;
    @Column(nullable = false)
    private String         modelName;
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

    public JobDescription getJobDescription()
    {
        return jobDescription;
    }

    public void setJobDescription(JobDescription jobDescription)
    {
        this.jobDescription = jobDescription;
    }

    public Double getSemanticScore()
    {
        return semanticScore;
    }

    public void setSemanticScore(Double semanticScore)
    {
        this.semanticScore = semanticScore;
    }

    public Double getLlmScore()
    {
        return llmScore;
    }

    public void setLlmScore(Double llmScore)
    {
        this.llmScore = llmScore;
    }

    public Double getFinalScore()
    {
        return finalScore;
    }

    public void setFinalScore(Double finalScore)
    {
        this.finalScore = finalScore;
    }

    public String getMatchedSkillsJson()
    {
        return matchedSkillsJson;
    }

    public void setMatchedSkillsJson(String matchedSkillsJson)
    {
        this.matchedSkillsJson = matchedSkillsJson;
    }

    public String getMissingSkillsJson()
    {
        return missingSkillsJson;
    }

    public void setMissingSkillsJson(String missingSkillsJson)
    {
        this.missingSkillsJson = missingSkillsJson;
    }

    public String getStrengthsJson()
    {
        return strengthsJson;
    }

    public void setStrengthsJson(String strengthsJson)
    {
        this.strengthsJson = strengthsJson;
    }

    public String getWeaknessesJson()
    {
        return weaknessesJson;
    }

    public void setWeaknessesJson(String weaknessesJson)
    {
        this.weaknessesJson = weaknessesJson;
    }

    public String getSummary()
    {
        return summary;
    }

    public void setSummary(String summary)
    {
        this.summary = summary;
    }

    public String getExplanation()
    {
        return explanation;
    }

    public void setExplanation(String explanation)
    {
        this.explanation = explanation;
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

    public Instant getCreatedAt()
    {
        return createdAt;
    }
}
