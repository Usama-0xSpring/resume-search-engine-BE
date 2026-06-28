package com.example.resumeanalyzer.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "resume_documents")
public class ResumeDocument
{
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID         id;
    @Column(nullable = false)
    private String       originalFilename;
    @Column(nullable = false, unique = true)
    private String       storedFilename;
    @Column(nullable = false)
    private String       fileExtension;
    @Column(nullable = false)
    private String       contentType;
    @Column(nullable = false)
    private long         sizeInBytes;
    @Column(nullable = false)
    private String       storagePath;
    @Lob
    @Column(nullable = false, columnDefinition = "CLOB")
    private String       extractedText;
    @Lob
    @Column(columnDefinition = "CLOB")
    private String       embeddingJson;
    @Column
    private String       embeddingProvider;
    @Column
    private String       embeddingModelName;
    @Column
    private Instant      embeddingUpdatedAt;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ResumeStatus status = ResumeStatus.UPLOADED;
    @Column(nullable = false, updatable = false)
    private Instant      createdAt;
    @Column(nullable = false)
    private Instant      updatedAt;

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

    public String getOriginalFilename()
    {
        return originalFilename;
    }

    public void setOriginalFilename(String originalFilename)
    {
        this.originalFilename = originalFilename;
    }

    public String getStoredFilename()
    {
        return storedFilename;
    }

    public void setStoredFilename(String storedFilename)
    {
        this.storedFilename = storedFilename;
    }

    public String getFileExtension()
    {
        return fileExtension;
    }

    public void setFileExtension(String fileExtension)
    {
        this.fileExtension = fileExtension;
    }

    public String getContentType()
    {
        return contentType;
    }

    public void setContentType(String contentType)
    {
        this.contentType = contentType;
    }

    public long getSizeInBytes()
    {
        return sizeInBytes;
    }

    public void setSizeInBytes(long sizeInBytes)
    {
        this.sizeInBytes = sizeInBytes;
    }

    public String getStoragePath()
    {
        return storagePath;
    }

    public void setStoragePath(String storagePath)
    {
        this.storagePath = storagePath;
    }

    public String getExtractedText()
    {
        return extractedText;
    }

    public void setExtractedText(String extractedText)
    {
        this.extractedText = extractedText;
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

    public ResumeStatus getStatus()
    {
        return status;
    }

    public void setStatus(ResumeStatus status)
    {
        this.status = status;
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
