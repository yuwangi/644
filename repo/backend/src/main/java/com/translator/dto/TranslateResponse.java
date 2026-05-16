package com.translator.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TranslateResponse {
    
    private boolean success;
    private String translatedText;
    private UsageInfo usage;
    private String error;
    private String code;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UsageInfo {
        private Integer promptTokens;
        private Integer completionTokens;
        private Integer totalTokens;
    }
    
    public static TranslateResponse success(String translatedText, UsageInfo usage) {
        return TranslateResponse.builder()
                .success(true)
                .translatedText(translatedText)
                .usage(usage)
                .build();
    }
    
    public static TranslateResponse error(String error, String code) {
        return TranslateResponse.builder()
                .success(false)
                .error(error)
                .code(code)
                .build();
    }
}
