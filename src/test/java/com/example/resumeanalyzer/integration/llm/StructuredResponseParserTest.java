package com.example.resumeanalyzer.integration.llm;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.resumeanalyzer.dto.ResumeAnalysisResult;
import com.example.resumeanalyzer.exception.ResumeProcessingException;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

class StructuredResponseParserTest
{
    private final StructuredResponseParser parser = new StructuredResponseParser(new ObjectMapper());

    @Test
    void shouldParseStructuredJsonResponse()
    {
        String json = """
            {
              "personalInformation": {
                "fullName": "Alex Khan",
                "email": "alex@example.com",
                "phone": "123456789",
                "location": "Karachi",
                "linkedin": "linkedin.com/in/alex",
                "githubOrPortfolio": "github.com/alex"
              },
              "skills": ["Java", "Spring Boot"],
              "experience": [
                {
                  "company": "Acme",
                  "role": "Backend Engineer",
                  "duration": "2022-2025",
                  "highlights": ["Built REST APIs", "Worked with Docker"]
                }
              ],
              "education": [
                {
                  "institution": "NED University",
                  "degree": "BS Computer Science",
                  "year": "2022"
                }
              ],
              "strengths": ["Strong Java base"],
              "weaknesses": ["No explicit cloud experience"],
              "overallScore": 84,
              "summary": "Strong backend profile with clear Spring experience."
            }
            """;

        ResumeAnalysisResult result = parser.parse(json);

        assertThat(result.personalInformation().fullName()).isEqualTo("Alex Khan");
        assertThat(result.skills()).contains("Java", "Spring Boot");
        assertThat(result.overallScore()).isEqualTo(84);
    }

    @Test
    void shouldParseJsonWrappedInMarkdownAndAlternateFieldNames()
    {
        String json = """
            ```json
            {
              "personal_information": {
                "name": "Alex Khan",
                "email_address": "alex@example.com",
                "phone_number": "123456789",
                "city": "Karachi",
                "linkedin_url": "linkedin.com/in/alex",
                "github": "github.com/alex"
              },
              "technicalSkills": "Java, Spring Boot, Docker",
              "workExperience": [
                {
                  "organization": "Acme",
                  "title": "Backend Engineer",
                  "period": "2022-2025",
                  "achievements": ["Built REST APIs", "Worked with Docker"]
                }
              ],
              "educational_background": [
                {
                  "university": "NED University",
                  "qualification": "BS Computer Science",
                  "graduation_year": "2022"
                }
              ],
              "strong_points": ["Strong Java base"],
              "weak_points": ["No explicit cloud experience"],
              "overall_score": "84%",
              "overall_summary": "Strong backend profile with clear Spring experience."
            }
            ```
            """;

        ResumeAnalysisResult result = parser.parse(json);

        assertThat(result.personalInformation().fullName()).isEqualTo("Alex Khan");
        assertThat(result.skills()).contains("Java", "Spring Boot", "Docker");
        assertThat(result.experience()).hasSize(1);
        assertThat(result.education()).hasSize(1);
        assertThat(result.overallScore()).isEqualTo(84);
    }

    @Test
    void shouldFailForIncompleteJson()
    {
        String truncatedJson = """
            {
              "education": [
                {
                  "degree": "Bachelors in Computer Sciences",
                  "institution": "University of Central Punjab(UCP)",
                  "year": "2018 -
            """;

        assertThatThrownBy(() -> parser.parse(truncatedJson))
            .isInstanceOf(ResumeProcessingException.class)
            .hasMessage("The model response could not be converted into the expected JSON structure.");
    }
}
