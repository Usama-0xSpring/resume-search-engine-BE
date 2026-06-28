package com.example.resumeanalyzer.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.ai")
public class AiProperties
{
    private String provider           = "none";
    private String modelName          = "not-configured";
    private String embeddingModelName = "not-configured";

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

    public String getEmbeddingModelName()
    {
        return embeddingModelName;
    }

    public void setEmbeddingModelName(String embeddingModelName)
    {
        this.embeddingModelName = embeddingModelName;
    }
}
