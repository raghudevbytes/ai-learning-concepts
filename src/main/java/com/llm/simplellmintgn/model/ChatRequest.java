package com.llm.simplellmintgn.model;

import jakarta.validation.constraints.NotBlank;

public record ChatRequest(@NotBlank String message) {
}
