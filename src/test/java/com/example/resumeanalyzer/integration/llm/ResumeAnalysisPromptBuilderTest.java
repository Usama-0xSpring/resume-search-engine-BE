package com.example.resumeanalyzer.integration.llm;

import com.example.resumeanalyzer.config.AnalysisProperties;
import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

class ResumeAnalysisPromptBuilderTest
{

    @Test
    void shouldAppendStructuredFormatInstructions()
    {
        AnalysisProperties properties = new AnalysisProperties();
        StructuredResponseParser parser = new StructuredResponseParser(new ObjectMapper());
        ResumeAnalysisPromptBuilder builder = new ResumeAnalysisPromptBuilder(parser, properties);

        ResumeAnalysisPromptBuilder.PromptPayload promptPayload =
            builder.build("Java developer with Spring Boot and Docker experience.");

        assertThat(promptPayload.systemMessage()).contains("expert technical recruiter");
        assertThat(promptPayload.userMessage()).contains("Resume text:");
        assertThat(promptPayload.userMessage()).contains("overallScore");
        assertThat(promptPayload.userMessage()).contains("JSON");
    }
}
