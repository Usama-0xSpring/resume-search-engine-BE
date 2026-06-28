package com.example.resumeanalyzer.integration.llm;

import com.example.resumeanalyzer.dto.ResumeMatchResult;
import com.example.resumeanalyzer.exception.ResumeProcessingException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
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
public class ResumeMatchStructuredResponseParser
{
    private static final Pattern NUMERIC_PATTERN = Pattern.compile("-?\\d+(?:\\.\\d+)?");
    private final BeanOutputConverter<ResumeMatchResult> outputConverter =
        new BeanOutputConverter<>(ResumeMatchResult.class);
    private final ObjectMapper objectMapper;

    public String formatInstructions()
    {
        return this.outputConverter.getFormat();
    }

    public ResumeMatchResult parse(String rawContent)
    {
        try
        {
            return parseJsonObject(rawContent);
        }
        catch (Exception exception)
        {
            log.warn("Resume match JSON conversion failed. Response preview: {}", preview(rawContent), exception);
            throw new ResumeProcessingException(
                "The model response could not be converted into the expected resume match JSON structure.",
                exception
            );
        }
    }

    private ResumeMatchResult parseJsonObject(String rawContent) throws Exception
    {
        String normalizedJson = extractJsonObject(rawContent);
        JsonNode root = this.objectMapper.readTree(normalizedJson);

        return new ResumeMatchResult(
            readStringList(root, "matchedSkills", "matched_skills", "matchedSkill", "matched_skills_list"),
            readStringList(root, "missingSkills", "missing_skills", "missingSkill", "missing_skills_list"),
            readStringList(root, "strengths", "strongPoints", "strong_points"),
            readStringList(root, "weaknesses", "gaps", "weak_points", "weaknessesList"),
            readDouble(root, "llmScore", "llm_score", "score", "aiScore", "ai_score"),
            readDouble(root, "finalScore", "final_score", "overallScore", "overall_score", "totalScore", "total_score"),
            readString(root, "summary", "matchSummary", "match_summary"),
            readString(root, "explanation", "reasoning", "details", "justification")
        );
    }

    private String extractJsonObject(String rawContent)
    {
        if (!StringUtils.hasText(rawContent))
        {
            throw new IllegalArgumentException("The model returned an empty match response.");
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
            throw new IllegalArgumentException("No JSON object start was found in the match response.");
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

        throw new IllegalArgumentException("No complete JSON object was found in the match response.");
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
                if (item != null && !item.isNull())
                {
                    String value = item.asText()
                                       .trim();
                    if (!value.isEmpty())
                    {
                        values.add(value);
                    }
                }
            }
            return values;
        }

        String scalar = node.asText()
                            .trim();
        if (scalar.isEmpty())
        {
            return List.of();
        }

        return splitScalarList(scalar);
    }

    private Double readDouble(JsonNode root, String... candidateNames)
    {
        JsonNode node = findNode(root, candidateNames);
        if (node == null || node.isNull())
        {
            return null;
        }

        if (node.isNumber())
        {
            return node.asDouble();
        }

        String value = node.asText()
                           .trim();
        if (value.isEmpty())
        {
            return null;
        }

        return parseFlexibleDouble(value);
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
                         .flatMap(line -> List.of(line.split(","))
                                              .stream())
                         .map(String::trim)
                         .map(value -> value.replaceFirst("^(?:[*-]|\\d+[.)])\\s*", ""))
                         .filter(StringUtils::hasText)
                         .toList();
    }

    private Double parseFlexibleDouble(String value)
    {
        String normalized = value.trim()
                                 .replace("%", "");

        Matcher matcher = NUMERIC_PATTERN.matcher(normalized);
        if (!matcher.find())
        {
            throw new IllegalArgumentException("Could not parse a numeric score from: " + value);
        }

        return Double.parseDouble(matcher.group());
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
