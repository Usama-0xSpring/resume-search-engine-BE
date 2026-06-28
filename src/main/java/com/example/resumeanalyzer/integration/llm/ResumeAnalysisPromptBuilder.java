package com.example.resumeanalyzer.integration.llm;

import com.example.resumeanalyzer.config.AnalysisProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ResumeAnalysisPromptBuilder
{
    private final StructuredResponseParser structuredResponseParser;
    private final AnalysisProperties       analysisProperties;

    public PromptPayload build(String extractedResumeText)
    {
        return buildPrompt(extractedResumeText, false);
    }

    public PromptPayload buildCompactRetry(String extractedResumeText)
    {
        return buildPrompt(extractedResumeText, true);
    }

    private PromptPayload buildPrompt(String extractedResumeText, boolean compactMode)
    {
        String normalizedResumeText = truncate(extractedResumeText);
        String systemMessage = """
            You are an expert technical recruiter and resume reviewer.
            Analyze the provided resume and produce a fair, evidence-based assessment.
            Use only information that appears in the resume text.
            If information is missing, return empty strings, empty arrays, or null values rather than inventing details.
            The overallScore must be an integer from 0 to 100.
            The summary should be concise and practical.
            Return valid JSON only. Do not include markdown, code fences, explanations, or any text before or after the JSON object.
            """;

        String userMessage = """
            Analyze the following resume.
            
            Focus on:
            1. personalInformation
            2. skills
            3. experience
            4. education
            5. strengths
            6. weaknesses
            7. overallScore
            8. summary
            
            Keep the JSON compact and easy to parse:
            - skills: at most 12 items
            - experience: at most 4 items
            - highlights inside each experience item: at most 4 items
            - education: at most 3 items
            - strengths: at most 5 items
            - weaknesses: at most 5 items
            - summary: at most 90 words
            
            Resume text:
            ---
            %s
            ---
            
            %s
            """.formatted(normalizedResumeText, compactMode
                ? this.structuredResponseParser.formatInstructions()
                  + "\nReturn the smallest valid JSON object that satisfies this schema. Do not truncate strings."
                : this.structuredResponseParser.formatInstructions());

        return new PromptPayload(systemMessage, userMessage);
    }

    private String truncate(String text)
    {
        if (text.length() <= this.analysisProperties.getMaxResumeCharacters())
        {
            return text;
        }
        return text.substring(0, this.analysisProperties.getMaxResumeCharacters())
               + "\n\n[Resume text truncated to stay within the prompt budget.]";
    }

    public record PromptPayload(String systemMessage, String userMessage)
    {
    }
}
