package com.translator.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LLMConfig {
    
    @NotBlank(message = "API endpoint is required")
    private String endpoint;
    
    @NotBlank(message = "API key is required")
    private String apiKey;
    
    @NotBlank(message = "Model is required")
    private String model;
    
    @NotNull(message = "Temperature is required")
    private Double temperature;
    
    @NotNull(message = "Max tokens is required")
    private Integer maxTokens;
}
