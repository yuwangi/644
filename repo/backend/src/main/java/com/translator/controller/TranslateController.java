package com.translator.controller;

import com.translator.dto.TranslateRequest;
import com.translator.dto.TranslateResponse;
import com.translator.service.LLMService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TranslateController {

    private final LLMService llmService;

    @PostMapping("/translate")
    public ResponseEntity<TranslateResponse> translate(@Valid @RequestBody TranslateRequest request) {
        log.info("Received translation request: {} -> {}", 
                request.getSourceLang(), request.getTargetLang());
        
        TranslateResponse response = llmService.translate(
                request.getText(),
                request.getSourceLang(),
                request.getTargetLang(),
                request.getLlmConfig(),
                request.getSystemPrompt()
        );
        
        return ResponseEntity.ok(response);
    }
}
