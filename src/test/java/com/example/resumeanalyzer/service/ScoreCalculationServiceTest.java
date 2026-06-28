package com.example.resumeanalyzer.service;

import org.junit.jupiter.api.Test;

import com.example.resumeanalyzer.config.MatchingProperties;

import static org.assertj.core.api.Assertions.assertThat;

class ScoreCalculationServiceTest {

    private final MatchingProperties matchingProperties = new MatchingProperties();
    private final ScoreCalculationService scoreCalculationService =
            new ScoreCalculationService(this.matchingProperties);

    @Test
    void shouldConvertCosineSimilarityIntoRoundedPercentage() {
        assertThat(this.scoreCalculationService.semanticScoreFromSimilarity(0.87654)).isEqualTo(87.65);
    }

    @Test
    void shouldClampOutOfRangeLlmScores() {
        assertThat(this.scoreCalculationService.normalizeScore(125.0, 68.5)).isEqualTo(100.0);
        assertThat(this.scoreCalculationService.normalizeScore(-12.0, 68.5)).isEqualTo(0.0);
        assertThat(this.scoreCalculationService.normalizeScore(null, 68.5)).isEqualTo(68.5);
    }

    @Test
    void shouldPreferProviderFinalScoreWhenItIsPresent() {
        assertThat(this.scoreCalculationService.resolveFinalScore(81.0, 64.0, 91.276)).isEqualTo(91.28);
    }

    @Test
    void shouldCombineSemanticAndLlmScoresUsingConfiguredWeights() {
        this.matchingProperties.setSemanticWeight(0.70);
        this.matchingProperties.setLlmWeight(0.30);

        assertThat(this.scoreCalculationService.resolveFinalScore(80.0, 60.0, null)).isEqualTo(74.0);
    }
}
