package com.fitness.userservice.controller.controller;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handle(Exception ex) {
        ex.printStackTrace();
        Throwable root = ex;
        while (root.getCause() != null) root = root.getCause();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", ex.getClass().getSimpleName(),
                        "rootCause", String.valueOf(root.getMessage())));
    }
}