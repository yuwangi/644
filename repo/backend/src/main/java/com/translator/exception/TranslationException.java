package com.translator.exception;

public class TranslationException extends RuntimeException {
    
    private final String code;
    
    public TranslationException(String message, String code) {
        super(message);
        this.code = code;
    }
    
    public TranslationException(String message, String code, Throwable cause) {
        super(message, cause);
        this.code = code;
    }
    
    public String getCode() {
        return code;
    }
}
