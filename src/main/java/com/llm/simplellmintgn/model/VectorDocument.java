package com.llm.simplellmintgn.model;

import java.util.Map;

public record VectorDocument(String id, String content, Map<String, String> metadata, float[] embedding) {
}
