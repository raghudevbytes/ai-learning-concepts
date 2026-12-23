package com.llm.simplellmintgn.model;

import java.util.Map;

public record SearchResult(String id,
                           String content,
                           Map<String, String> metadata,
                           double score) {
}
