package com.translator.service;

import com.translator.dto.LLMConfig;
import com.translator.dto.TranslateResponse;

public interface LLMService {
    
    /**
     * Translate text using LLM API
     * 
     * @param text Source text to translate
     * @param sourceLang Source language code
     * @param targetLang Target language code
     * @param config LLM configuration
     * @param systemPrompt System prompt template
     * @return Translation response with result and usage info
     */
    TranslateResponse translate(String text, String sourceLang, String targetLang, 
                                LLMConfig config, String systemPrompt);
}
