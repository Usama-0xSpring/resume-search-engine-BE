package com.example.resumeanalyzer.integration.llm;

import com.example.resumeanalyzer.config.MatchingProperties;
import com.example.resumeanalyzer.domain.JobDescription;
import com.example.resumeanalyzer.domain.ResumeDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ResumeMatchPromptBuilder
{
    private final ResumeMatchStructuredResponseParser responseParser;
    private final MatchingProperties                  matchingProperties;

    public PromptPayload build(ResumeDocument resumeDocument, JobDescription jobDescription, double semanticScore)
    {
        return buildPrompt(resumeDocument, jobDescription, semanticScore, false);
    }

    public PromptPayload buildCompactRetry(ResumeDocument resumeDocument, JobDescription jobDescription, double semanticScore)
    {
        return buildPrompt(resumeDocument, jobDescription, semanticScore, true);
    }

    private PromptPayload buildPrompt(
        ResumeDocument resumeDocument,
        JobDescription jobDescription,
        double semanticScore,
        boolean compactMode
    )
    {
        String systemMessage = """
            You are an expert recruiter evaluating how well a candidate resume matches a job description.
            You must return strict JSON only.
            Do not wrap the JSON in markdown.
            Return exactly one JSON object and no text before or after it.
            Use only evidence found in the provided resume and job description text.
            If information is missing, return empty arrays, empty strings, or null values rather than inventing details.
            Use these exact camelCase keys only: matchedSkills, missingSkills, strengths, weaknesses, llmScore, finalScore, summary, explanation.
            The llmScore must be a number from 0 to 100.
            The finalScore must be a number from 0 to 100.
            The summary should be concise and practical.
            The explanation should clearly justify the match decision with strengths and gaps, but stay short.
            Return a complete JSON object. Never stop in the middle of a string or array.
            """;

        String userMessage = """
            Compare this resume against the job description.
            
            Existing semantic score from embeddings: %.2f
            
            Job title:
            %s
            
            Job description:
            ---
            %s
            ---
            
            Required skills:
            ---
            %s
            ---
            
            Resume text:
            ---
            %s
            ---
            
            Return:
            1. matchedSkills
            2. missingSkills
            3. strengths
            4. weaknesses
            5. llmScore
            6. finalScore
            7. summary
            8. explanation

            Keep the JSON compact and easy to parse:
            - matchedSkills: at most 8 items
            - missingSkills: at most 8 items
            - strengths: at most 4 items
            - weaknesses: at most 4 items
            - summary: at most 60 words
            - explanation: at most 90 words
            - prefer short phrases instead of long sentences inside arrays

            Return only this JSON shape:
            {
              "matchedSkills": ["..."],
              "missingSkills": ["..."],
              "strengths": ["..."],
              "weaknesses": ["..."],
              "llmScore": 0,
              "finalScore": 0,
              "summary": "...",
              "explanation": "..."
            }
            
            %s
            """.formatted(
            semanticScore,
            nullSafe(jobDescription.getTitle()),
            truncate(jobDescription.getDescriptionText(), compactMode
                ? Math.min(this.matchingProperties.getMaxJobDescriptionCharactersForPrompt(), 4_000)
                : this.matchingProperties.getMaxJobDescriptionCharactersForPrompt()),
            truncate(jobDescription.getRequiredSkillsText(), compactMode
                ? Math.min(this.matchingProperties.getMaxJobDescriptionCharactersForPrompt(), 2_000)
                : this.matchingProperties.getMaxJobDescriptionCharactersForPrompt()),
            truncate(resumeDocument.getExtractedText(), compactMode
                ? Math.min(this.matchingProperties.getMaxResumeCharactersForPrompt(), 6_000)
                : this.matchingProperties.getMaxResumeCharactersForPrompt()),
            compactMode
                ? this.responseParser.formatInstructions()
                  + "\nReturn the smallest valid JSON object that satisfies this schema. Do not truncate strings."
                : this.responseParser.formatInstructions()
        );

        return new PromptPayload(systemMessage, userMessage);
    }

    private String truncate(String text, int maxCharacters)
    {
        if (text == null || text.isBlank())
        {
            return "";
        }
        if (text.length() <= maxCharacters)
        {
            return text;
        }
        return text.substring(0, maxCharacters) + "\n\n[Text truncated to stay within the prompt budget.]";
    }

    private String nullSafe(String value)
    {
        return value == null ? "" : value;
    }

    public record PromptPayload(String systemMessage, String userMessage)
    {
    }
}
