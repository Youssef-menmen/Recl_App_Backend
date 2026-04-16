package com.edudesk.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * ─────────────────────────────────────────────
 * GESTIONNAIRE D'ERREURS GLOBAL
 *
 * @RestControllerAdvice intercepte les exceptions non gérées dans tous
 * les controllers et retourne des réponses JSON claires au lieu de
 * pages d'erreur HTML illisibles.
 * ─────────────────────────────────────────────
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Gère les erreurs de validation (@Valid sur les DTOs).
     * Retourne un map des champs invalides avec leur message d'erreur.
     *
     * Exemple de réponse :
     * {
     *   "email": "Format d'email invalide",
     *   "subject": "L'objet est obligatoire"
     * }
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(
            MethodArgumentNotValidException ex
    ) {
        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName    = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        log.warn("Erreurs de validation : {}", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }

    /**
     * Gère toutes les autres exceptions inattendues.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGenericError(Exception ex) {
        log.error("Erreur inattendue : {}", ex.getMessage(), ex);
        Map<String, String> error = new HashMap<>();
        error.put("message", "Une erreur interne est survenue : " + ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
