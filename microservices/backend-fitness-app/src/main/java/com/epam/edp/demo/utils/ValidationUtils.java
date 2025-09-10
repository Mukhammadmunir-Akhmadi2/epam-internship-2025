package com.epam.edp.demo.utils;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;

import java.util.Map;

public class ValidationUtils {
    public static ResponseEntity<?> validate(BindingResult result) {
        if (result.hasErrors()) {
            StringBuilder errors = new StringBuilder();
            result.getFieldErrors().forEach(fieldError ->
                    errors.append(fieldError.getField()).append(": ").append(fieldError.getDefaultMessage()).append(";\n"));
            return ResponseEntity.status(400).body(Map.of("message", errors.toString()));
        }
        return null;
    }
}
