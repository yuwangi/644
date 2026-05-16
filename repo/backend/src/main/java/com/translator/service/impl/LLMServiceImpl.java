package com.translator.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.translator.dto.LLMConfig;
import com.translator.dto.TranslateResponse;
import com.translator.exception.TranslationException;
import com.translator.service.LLMService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class LLMServiceImpl implements LLMService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public TranslateResponse translate(String text, String sourceLang, String targetLang,
                                       LLMConfig config, String systemPrompt) {
        try {
            log.info("Translating from {} to {}", sourceLang, targetLang);
            
            // Build prompt
            String formattedPrompt = formatPrompt(systemPrompt, sourceLang, targetLang, text);
            
            // Build request body for OpenAI-compatible API
            Map<String, Object> requestBody = buildRequestBody(formattedPrompt, config);
            
            // Call LLM API
            String response = callLLMAPI(config.getEndpoint(), config.getApiKey(), requestBody);
            
            // Parse response
            return parseResponse(response);
            
        } catch (TranslationException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Translation failed", ex);
            throw new TranslationException("Translation failed: " + ex.getMessage(), "LLM_ERROR", ex);
        }
    }

    private String formatPrompt(String template, String sourceLang, String targetLang, String text) {
        return template
                .replace("{source_lang}", sourceLang)
                .replace("{target_lang}", targetLang)
                .replace("{text}", text);
    }

    private Map<String, Object> buildRequestBody(String prompt, LLMConfig config) {
        Map<String, Object> body = new HashMap<>();
        body.put("model", config.getModel());
        body.put("temperature", config.getTemperature());
        body.put("max_tokens", config.getMaxTokens());
        
        // Build messages array
        Map<String, String> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", prompt);
        
        body.put("messages", List.of(userMessage));
        
        return body;
    }

    private String callLLMAPI(String endpoint, String apiKey, Map<String, Object> requestBody) {
        try {
            return webClient.post()
                    .uri(endpoint)
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .onStatus(
                        status -> status.is4xxClientError() || status.is5xxServerError(),
                        response -> response.bodyToMono(String.class).flatMap(error -> {
                            log.error("LLM API error: {}", error);
                            return Mono.error(new TranslationException(
                                "LLM API error: " + error, "LLM_API_ERROR"));
                        })
                    )
                    .bodyToMono(String.class)
                    .block();
        } catch (Exception ex) {
            log.error("Failed to call LLM API", ex);
            throw new TranslationException("Failed to call LLM API: " + ex.getMessage(), 
                                          "API_CALL_ERROR", ex);
        }
    }

    private TranslateResponse parseResponse(String response) {
        try {
            JsonNode root = objectMapper.readTree(response);
            
            // Extract translated text
            String translatedText = root.path("choices")
                    .path(0)
                    .path("message")
                    .path("content")
                    .asText();
            
            if (translatedText == null || translatedText.isEmpty()) {
                throw new TranslationException("Empty response from LLM", "EMPTY_RESPONSE");
            }
            
            // Extract usage info
            JsonNode usage = root.path("usage");
            TranslateResponse.UsageInfo usageInfo = TranslateResponse.UsageInfo.builder()
                    .promptTokens(usage.path("prompt_tokens").asInt(0))
                    .completionTokens(usage.path("completion_tokens").asInt(0))
                    .totalTokens(usage.path("total_tokens").asInt(0))
                    .build();
            
            return TranslateResponse.success(translatedText, usageInfo);
            
        } catch (Exception ex) {
            log.error("Failed to parse LLM response", ex);
            throw new TranslationException("Failed to parse response: " + ex.getMessage(), 
                                          "PARSE_ERROR", ex);
        }
    }
}
