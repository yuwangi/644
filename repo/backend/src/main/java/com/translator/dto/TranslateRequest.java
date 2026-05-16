package com.translator.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TranslateRequest {
    
    @NotBlank(message = "Text is required")
    private String text;
    
    @NotBlank(message = "Source language is required")
    private String sourceLang;
    
    @NotBlank(message = "Target language is required")
    private String targetLang;
    
    @NotNull(message = "LLM config is required")
    @Valid
    private LLMConfig llmConfig;
    
    @NotBlank(message = "System prompt is required")
    private String systemPrompt;
}
