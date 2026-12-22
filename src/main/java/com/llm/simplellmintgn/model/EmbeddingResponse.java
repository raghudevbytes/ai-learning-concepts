package com.llm.simplellmintgn.model;

public record EmbeddingResponse(
        int dimensions,
        float[] vector
) {
}