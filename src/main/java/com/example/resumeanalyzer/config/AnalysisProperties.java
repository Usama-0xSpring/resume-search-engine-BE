package com.example.resumeanalyzer.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.analysis")
public class AnalysisProperties
{
    private int maxResumeCharacters = 14_000;
    private int previewCharacters   = 220;

    public int getMaxResumeCharacters()
    {
        return maxResumeCharacters;
    }

    public void setMaxResumeCharacters(int maxResumeCharacters)
    {
        this.maxResumeCharacters = maxResumeCharacters;
    }

    public int getPreviewCharacters()
    {
        return previewCharacters;
    }

    public void setPreviewCharacters(int previewCharacters)
    {
        this.previewCharacters = previewCharacters;
    }
}

