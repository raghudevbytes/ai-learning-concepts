package com.llm.simplellmintgn.utils;

public class VectorUtils {

    public static double cosineSimilarity(
            float[] vectorA,
            float[] vectorB) {

        if (vectorA.length != vectorB.length
                || vectorA.length == 0) {
            throw new IllegalArgumentException(
                    "Invalid vector dimensions");
        }

        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (int i = 0; i < vectorA.length; i++) {

            dotProduct += (double) vectorA[i] * vectorB[i];

            normA += (double) vectorA[i] * vectorA[i];

            normB += (double) vectorB[i] * vectorB[i];
        }

        if (normA == 0 || normB == 0) {
            throw new IllegalArgumentException(
                    "Cosine similarity is undefined for zero vectors");
        }

        return dotProduct /
                (Math.sqrt(normA) * Math.sqrt(normB));
    }
}
