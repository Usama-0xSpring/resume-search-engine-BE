package com.example.resumeanalyzer.integration.llm;

import com.example.resumeanalyzer.dto.ResumeAnalysisResult;
import com.example.resumeanalyzer.exception.ResumeProcessingException;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class StructuredResponseParser
{
    private final BeanOutputConverter<ResumeAnalysisResult> outputConverter =
        new BeanOutputConverter<>(ResumeAnalysisResult.class);
    private final ObjectMapper objectMapper;

    public String formatInstructions()
    {
        return this.outputConverter.getFormat();
    }

    public ResumeAnalysisResult parse(String rawContent)
    {
        try
        {
            return parseJsonObject(rawContent);
        }
        catch (Exception exception)
        {
            log.warn("Resume analysis JSON conversion failed. Response preview: {}", preview(rawContent), exception);
            throw new ResumeProcessingException("The model response could not be converted into the expected JSON structure.",
                                                exception);
        }
    }

    private ResumeAnalysisResult parseJsonObject(String rawContent) throws Exception
    {
        String normalizedJson = extractJsonObject(rawContent);
        JsonNode root = this.objectMapper.readTree(normalizedJson);

        return new ResumeAnalysisResult(
            readPersonalInformation(root),
            readStringList(root, "skills", "technicalSkills", "technical_skills"),
            readExperienceList(root, "experience", "workExperience", "work_experience"),
            readEducationList(root, "education", "educationalBackground", "educational_background"),
            readStringList(root, "strengths", "strongPoints", "strong_points"),
            readStringList(root, "weaknesses", "gaps", "weakPoints", "weak_points"),
            readInteger(root, "overallScore", "overall_score", "score"),
            readString(root, "summary", "overallSummary", "overall_summary")
        );
    }

    private ResumeAnalysisResult.PersonalInformation readPersonalInformation(JsonNode root)
    {
        JsonNode node = findNode(root, "personalInformation", "personal_information", "contactInformation", "contact_information");
        if (node == null || node.isNull() || !node.isObject())
        {
            return new ResumeAnalysisResult.PersonalInformation(null, null, null, null, null, null);
        }

        return new ResumeAnalysisResult.PersonalInformation(
            readString(node, "fullName", "full_name", "name"),
            readString(node, "email", "emailAddress", "email_address"),
            readString(node, "phone", "phoneNumber", "phone_number", "contactNumber", "contact_number"),
            readString(node, "location", "city", "address"),
            readString(node, "linkedin", "linkedinUrl", "linkedin_url"),
            readString(node, "githubOrPortfolio", "github", "portfolio", "github_or_portfolio")
        );
    }

    private List<ResumeAnalysisResult.ExperienceItem> readExperienceList(JsonNode root, String... candidateNames)
    {
        JsonNode node = findNode(root, candidateNames);
        if (node == null || node.isNull() || !node.isArray())
        {
            return List.of();
        }

        List<ResumeAnalysisResult.ExperienceItem> items = new ArrayList<>();
        for (JsonNode item : node)
        {
            if (item == null || item.isNull() || !item.isObject())
            {
                continue;
            }

            items.add(new ResumeAnalysisResult.ExperienceItem(
                readString(item, "company", "organization", "employer"),
                readString(item, "role", "title", "position"),
                readString(item, "duration", "period", "timeline"),
                readStringList(item, "highlights", "responsibilities", "achievements")
            ));
        }
        return items;
    }

    private List<ResumeAnalysisResult.EducationItem> readEducationList(JsonNode root, String... candidateNames)
    {
        JsonNode node = findNode(root, candidateNames);
        if (node == null || node.isNull() || !node.isArray())
        {
            return List.of();
        }

        List<ResumeAnalysisResult.EducationItem> items = new ArrayList<>();
        for (JsonNode item : node)
        {
            if (item == null || item.isNull() || !item.isObject())
            {
                continue;
            }

            items.add(new ResumeAnalysisResult.EducationItem(
                readString(item, "institution", "school", "university", "college"),
                readString(item, "degree", "qualification", "program"),
                readString(item, "year", "graduationYear", "graduation_year", "period")
            ));
        }
        return items;
    }

    private List<String> readStringList(JsonNode root, String... candidateNames)
    {
        JsonNode node = findNode(root, candidateNames);
        if (node == null || node.isNull())
        {
            return List.of();
        }

        if (node.isArray())
        {
            List<String> values = new ArrayList<>();
            for (JsonNode item : node)
            {
                if (item == null || item.isNull())
                {
                    continue;
                }

                String value = item.asText().trim();
                if (StringUtils.hasText(value))
                {
                    values.add(value);
                }
            }
            return values;
        }

        String scalar = node.asText().trim();
        if (!StringUtils.hasText(scalar))
        {
            return List.of();
        }

        return splitScalarList(scalar);
    }

    private Integer readInteger(JsonNode root, String... candidateNames)
    {
        JsonNode node = findNode(root, candidateNames);
        if (node == null || node.isNull())
        {
            return null;
        }

        if (node.isInt() || node.isLong())
        {
            return node.asInt();
        }

        String value = node.asText().trim().replace("%", "");
        if (!StringUtils.hasText(value))
        {
            return null;
        }

        try
        {
            return Integer.parseInt(value.replaceAll("[^0-9-]", ""));
        }
        catch (NumberFormatException exception)
        {
            return null;
        }
    }

    private String readString(JsonNode root, String... candidateNames)
    {
        JsonNode node = findNode(root, candidateNames);
        if (node == null || node.isNull())
        {
            return null;
        }

        String value = node.asText();
        return value == null ? null : value.trim();
    }

    private JsonNode findNode(JsonNode root, String... candidateNames)
    {
        for (String candidateName : candidateNames)
        {
            JsonNode node = root.get(candidateName);
            if (node != null)
            {
                return node;
            }
        }
        return null;
    }

    private List<String> splitScalarList(String scalar)
    {
        String normalized = scalar.replace("\r", "\n");
        if (!normalized.contains(",") && !normalized.contains("\n"))
        {
            return List.of(normalized);
        }

        return normalized.lines()
                         .flatMap(line -> List.of(line.split(",")).stream())
                         .map(String::trim)
                         .map(value -> value.replaceFirst("^(?:[*-]|\\d+[.)])\\s*", ""))
                         .filter(StringUtils::hasText)
                         .toList();
    }

    private String extractJsonObject(String rawContent)
    {
        if (!StringUtils.hasText(rawContent))
        {
            throw new IllegalArgumentException("The model returned an empty analysis response.");
        }

        String trimmed = rawContent.trim();
        if (trimmed.startsWith("```"))
        {
            trimmed = trimmed.replaceFirst("^```(?:json)?\\s*", "")
                             .replaceFirst("\\s*```$", "")
                             .trim();
        }

        int start = trimmed.indexOf('{');
        if (start < 0)
        {
            throw new IllegalArgumentException("No JSON object start was found in the analysis response.");
        }

        int braceDepth = 0;
        boolean insideString = false;
        boolean escaping = false;

        for (int index = start; index < trimmed.length(); index++)
        {
            char current = trimmed.charAt(index);

            if (escaping)
            {
                escaping = false;
                continue;
            }

            if (current == '\\' && insideString)
            {
                escaping = true;
                continue;
            }

            if (current == '"')
            {
                insideString = !insideString;
                continue;
            }

            if (insideString)
            {
                continue;
            }

            if (current == '{')
            {
                braceDepth++;
            }
            else if (current == '}')
            {
                braceDepth--;
                if (braceDepth == 0)
                {
                    return trimmed.substring(start, index + 1);
                }
            }
        }

        throw new IllegalArgumentException("No complete JSON object was found in the analysis response.");
    }

    private String preview(String rawContent)
    {
        if (rawContent == null)
        {
            return "<null>";
        }

        String normalized = rawContent.replace("\r", " ")
                                      .replace("\n", " ")
                                      .trim();
        if (normalized.length() <= 280)
        {
            return normalized;
        }
        return normalized.substring(0, 280) + "...";
    }
}
