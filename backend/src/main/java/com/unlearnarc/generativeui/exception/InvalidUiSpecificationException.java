package com.unlearnarc.generativeui.exception;

import java.util.List;

public class InvalidUiSpecificationException extends RuntimeException {
    private final List<String> violations;

    public InvalidUiSpecificationException(String message, List<String> violations) {
        super(message);
        this.violations = violations == null ? List.of() : List.copyOf(violations);
    }

    public List<String> getViolations() {
        return violations;
    }
}
