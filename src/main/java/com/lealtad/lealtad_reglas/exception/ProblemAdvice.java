package com.lealtad.lealtad_reglas.exception;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class ProblemAdvice {
    record Problem(String title, int status, String detail, String code) {}

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Problem> conflict(IllegalStateException ex) {
        return ResponseEntity.status(409).contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(new Problem("Conflicto", 409, ex.getMessage(), "BUSINESS_CONFLICT"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Problem> internal(Exception ex) {
        return ResponseEntity.status(500).contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(new Problem("Error interno", 500, "Unexpected error", "INTERNAL_ERROR"));
    }
}
