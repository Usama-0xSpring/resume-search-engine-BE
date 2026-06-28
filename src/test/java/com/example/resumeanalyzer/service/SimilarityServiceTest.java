package com.example.resumeanalyzer.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SimilarityServiceTest {

    private final SimilarityService similarityService = new SimilarityService();

    @Test
    void shouldReturnOneForIdenticalVectors() {
        double similarity = this.similarityService.cosineSimilarity(
                new float[] {1.0f, 2.0f, 3.0f},
                new float[] {1.0f, 2.0f, 3.0f}
        );

        assertThat(similarity).isEqualTo(1.0);
    }

    @Test
    void shouldReturnZeroWhenEitherVectorHasNoMagnitude() {
        double similarity = this.similarityService.cosineSimilarity(
                new float[] {0.0f, 0.0f, 0.0f},
                new float[] {4.0f, 5.0f, 6.0f}
        );

        assertThat(similarity).isZero();
    }

    @Test
    void shouldRejectVectorsWithDifferentDimensions() {
        assertThatThrownBy(() -> this.similarityService.cosineSimilarity(
                new float[] {1.0f, 2.0f},
                new float[] {1.0f, 2.0f, 3.0f}
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Embedding vectors must have the same dimensionality.");
    }
}
