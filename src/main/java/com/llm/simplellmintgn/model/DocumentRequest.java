package com.llm.simplellmintgn.model;

import java.util.Map;

public record DocumentRequest(
        String id,
        String content,
        Map<String, String> metadata
) {
}