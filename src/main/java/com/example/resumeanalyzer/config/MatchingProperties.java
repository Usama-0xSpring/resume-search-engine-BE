package com.example.resumeanalyzer.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.matching")
public class MatchingProperties
{
    private int    maxResumeCharactersForEmbedding         = 12_000;
    private int    maxJobDescriptionCharactersForEmbedding = 8_000;
    private int    maxResumeCharactersForPrompt            = 11_000;
    private int    maxJobDescriptionCharactersForPrompt    = 5_500;
    private double semanticWeight                          = 0.65;
    private double llmWeight                               = 0.35;

    public int getMaxResumeCharactersForEmbedding()
    {
        return maxResumeCharactersForEmbedding;
    }

    public void setMaxResumeCharactersForEmbedding(int maxResumeCharactersForEmbedding)
    {
        this.maxResumeCharactersForEmbedding = maxResumeCharactersForEmbedding;
    }

    public int getMaxJobDescriptionCharactersForEmbedding()
    {
        return maxJobDescriptionCharactersForEmbedding;
    }

    public void setMaxJobDescriptionCharactersForEmbedding(int maxJobDescriptionCharactersForEmbedding)
    {
        this.maxJobDescriptionCharactersForEmbedding = maxJobDescriptionCharactersForEmbedding;
    }

    public int getMaxResumeCharactersForPrompt()
    {
        return maxResumeCharactersForPrompt;
    }

    public void setMaxResumeCharactersForPrompt(int maxResumeCharactersForPrompt)
    {
        this.maxResumeCharactersForPrompt = maxResumeCharactersForPrompt;
    }

    public int getMaxJobDescriptionCharactersForPrompt()
    {
        return maxJobDescriptionCharactersForPrompt;
    }

    public void setMaxJobDescriptionCharactersForPrompt(int maxJobDescriptionCharactersForPrompt)
    {
        this.maxJobDescriptionCharactersForPrompt = maxJobDescriptionCharactersForPrompt;
    }

    public double getSemanticWeight()
    {
        return semanticWeight;
    }

    public void setSemanticWeight(double semanticWeight)
    {
        this.semanticWeight = semanticWeight;
    }

    public double getLlmWeight()
    {
        return llmWeight;
    }

    public void setLlmWeight(double llmWeight)
    {
        this.llmWeight = llmWeight;
    }
}
