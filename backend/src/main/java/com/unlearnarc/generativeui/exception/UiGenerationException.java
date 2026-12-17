package com.unlearnarc.generativeui.exception;

public class UiGenerationException extends RuntimeException {
    public UiGenerationException(String message) {
        super(message);
    }

    public UiGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}
