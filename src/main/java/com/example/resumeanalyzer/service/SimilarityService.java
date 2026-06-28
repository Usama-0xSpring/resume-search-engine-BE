package com.example.resumeanalyzer.service;

import org.springframework.stereotype.Service;

@Service
public class SimilarityService
{
    public double cosineSimilarity(float[] left, float[] right)
    {
        if (left.length != right.length)
        {
            throw new IllegalArgumentException("Embedding vectors must have the same dimensionality.");
        }

        double dotProduct = 0.0;
        double leftMagnitude = 0.0;
        double rightMagnitude = 0.0;

        for (int index = 0; index < left.length; index++)
        {
            dotProduct += left[index] * right[index];
            leftMagnitude += left[index] * left[index];
            rightMagnitude += right[index] * right[index];
        }

        if (leftMagnitude == 0.0 || rightMagnitude == 0.0)
        {
            return 0.0;
        }

        return dotProduct / ( Math.sqrt(leftMagnitude) * Math.sqrt(rightMagnitude) );
    }
}

