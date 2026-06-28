package com.example.resumeanalyzer.integration.llm;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import com.example.resumeanalyzer.dto.ResumeMatchResult;

import static org.assertj.core.api.Assertions.assertThat;

class ResumeMatchStructuredResponseParserTest
{
    private final ResumeMatchStructuredResponseParser parser =
        new ResumeMatchStructuredResponseParser(new ObjectMapper());

    @Test
    void shouldParseStrictJsonResponse()
    {
        String json = """
            {
              "matchedSkills": ["Java", "Spring Boot"],
              "missingSkills": ["Kubernetes"],
              "strengths": ["Strong backend fundamentals"],
              "weaknesses": ["No cloud production experience"],
              "llmScore": 82,
              "finalScore": 79.5,
              "summary": "Strong backend profile with a cloud gap.",
              "explanation": "The candidate matches the backend stack but lacks Kubernetes delivery experience."
            }
            """;

        ResumeMatchResult result = this.parser.parse(json);

        assertThat(result.matchedSkills()).containsExactly("Java", "Spring Boot");
        assertThat(result.missingSkills()).containsExactly("Kubernetes");
        assertThat(result.llmScore()).isEqualTo(82.0);
        assertThat(result.finalScore()).isEqualTo(79.5);
    }

    @Test
    void shouldParseFencedJsonResponseWithExtraText()
    {
        String json = """
            Here is the match result:

            ```json
            {
              "matchedSkills": ["Java", "Spring Boot"],
              "missingSkills": ["Kubernetes"],
              "strengths": ["Strong backend fundamentals"],
              "weaknesses": ["No cloud production experience"],
              "llmScore": 82,
              "finalScore": 79.5,
              "summary": "Strong backend profile with a cloud gap.",
              "explanation": "The candidate matches the backend stack but lacks Kubernetes delivery experience."
            }
            ```
            """;

        ResumeMatchResult result = this.parser.parse(json);

        assertThat(result.matchedSkills()).containsExactly("Java", "Spring Boot");
        assertThat(result.summary()).contains("cloud gap");
    }

    @Test
    void shouldParseAlternativeKeyNamesFromModel()
    {
        String json = """
            {
              "matched_skills": ["Java", "Spring Boot"],
              "missing_skills": ["Kubernetes"],
              "strengths": ["Strong backend fundamentals"],
              "gaps": ["No cloud production experience"],
              "llm_score": "82",
              "overall_score": "79.5",
              "match_summary": "Strong backend profile with a cloud gap.",
              "reasoning": "The candidate matches the backend stack but lacks Kubernetes delivery experience."
            }
            """;

        ResumeMatchResult result = this.parser.parse(json);

        assertThat(result.matchedSkills()).containsExactly("Java", "Spring Boot");
        assertThat(result.missingSkills()).containsExactly("Kubernetes");
        assertThat(result.weaknesses()).containsExactly("No cloud production experience");
        assertThat(result.llmScore()).isEqualTo(82.0);
        assertThat(result.finalScore()).isEqualTo(79.5);
        assertThat(result.explanation()).contains("Kubernetes");
    }

    @Test
    void shouldParseFlexibleNumericFormatsAndScalarLists()
    {
        String json = """
            {
              "matchedSkills": "Java, Spring Boot, REST APIs",
              "missingSkills": "- Kubernetes\\n- Terraform",
              "strengths": "Backend ownership",
              "weaknesses": "Limited cloud depth",
              "llmScore": "82%",
              "finalScore": "79.5 out of 100",
              "summary": "Solid backend alignment.",
              "explanation": "The profile is strong on Java and Spring, but cloud tooling is lighter."
            }
            """;

        ResumeMatchResult result = this.parser.parse(json);

        assertThat(result.matchedSkills()).containsExactly("Java", "Spring Boot", "REST APIs");
        assertThat(result.missingSkills()).containsExactly("Kubernetes", "Terraform");
        assertThat(result.llmScore()).isEqualTo(82.0);
        assertThat(result.finalScore()).isEqualTo(79.5);
    }
}
