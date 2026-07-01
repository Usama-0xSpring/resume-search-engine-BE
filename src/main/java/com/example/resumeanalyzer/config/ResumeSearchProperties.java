package com.example.resumeanalyzer.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.search")
public class ResumeSearchProperties
{
    private int     chunkSize          = 1800;
    private int     chunkOverlap       = 200;
    private int     maxIndexCharacters = 20_000;
    private int     defaultTopK        = 10;
    private double  defaultMinScore    = 0.55;
    private boolean enableLlmSummary   = false;

    public int getChunkSize()
    {
        return chunkSize;
    }

    public void setChunkSize(int chunkSize)
    {
        this.chunkSize = chunkSize;
    }

    public int getChunkOverlap()
    {
        return chunkOverlap;
    }

    public void setChunkOverlap(int chunkOverlap)
    {
        this.chunkOverlap = chunkOverlap;
    }

    public int getMaxIndexCharacters()
    {
        return maxIndexCharacters;
    }

    public void setMaxIndexCharacters(int maxIndexCharacters)
    {
        this.maxIndexCharacters = maxIndexCharacters;
    }

    public int getDefaultTopK()
    {
        return defaultTopK;
    }

    public void setDefaultTopK(int defaultTopK)
    {
        this.defaultTopK = defaultTopK;
    }

    public double getDefaultMinScore()
    {
        return defaultMinScore;
    }

    public void setDefaultMinScore(double defaultMinScore)
    {
        this.defaultMinScore = defaultMinScore;
    }

    public boolean isEnableLlmSummary()
    {
        return enableLlmSummary;
    }

    public void setEnableLlmSummary(boolean enableLlmSummary)
    {
        this.enableLlmSummary = enableLlmSummary;
    }
}
