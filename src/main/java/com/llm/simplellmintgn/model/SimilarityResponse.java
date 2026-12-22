package com.llm.simplellmintgn.model;

public record SimilarityResponse(
        String text1,
        String text2,
        double similarity
) {
}