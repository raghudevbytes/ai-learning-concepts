package com.llm.simplellmintgn.model;

public record SearchRequest(
        String query,
        int topK,
        double similarityThreshold
) {
}