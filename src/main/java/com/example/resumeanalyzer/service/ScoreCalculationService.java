package com.example.resumeanalyzer.service;

import com.example.resumeanalyzer.config.MatchingProperties;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Service;

@Service
public class ScoreCalculationService
{
    private final MatchingProperties matchingProperties;

    public ScoreCalculationService(MatchingProperties matchingProperties)
    {
        this.matchingProperties = matchingProperties;
    }

    public double semanticScoreFromSimilarity(double cosineSimilarity)
    {
        double clampedSimilarity = Math.max(0.0, Math.min(1.0, cosineSimilarity));
        return round(clampedSimilarity * 100.0);
    }

    public double normalizeScore(Double rawScore, double fallbackScore)
    {
        if (rawScore == null)
        {
            return round(fallbackScore);
        }
        return round(Math.max(0.0, Math.min(100.0, rawScore)));
    }

    public double resolveFinalScore(double semanticScore, double llmScore, Double providerFinalScore)
    {
        if (providerFinalScore != null)
        {
            return normalizeScore(providerFinalScore, semanticScore);
        }

        double semanticWeight = this.matchingProperties.getSemanticWeight();
        double llmWeight = this.matchingProperties.getLlmWeight();
        double weightedScore = ( semanticScore * semanticWeight ) + ( llmScore * llmWeight );
        return round(weightedScore);
    }

    private double round(double value)
    {
        return BigDecimal.valueOf(value)
                         .setScale(2, RoundingMode.HALF_UP)
                         .doubleValue();
    }
}
