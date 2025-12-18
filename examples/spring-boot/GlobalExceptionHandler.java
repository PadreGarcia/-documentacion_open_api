package com.empresa.servicio.exception;

import com.empresa.servicio.api.model.ApiResponseEnvelope;
import com.empresa.servicio.api.model.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.Instant;
import java.util.UUID;

/**
 * Manejador global de excepciones.
 *
 * Instrucciones:
 * 1. Copiar al paquete exception del proyecto
 * 2. Agregar excepciones específicas del dominio
 * 3. Ajustar códigos de error según catálogo
 *
 * Referencia: documentacion_open_api/schemas/error-codes.json
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String HEADER_CORRELATION_ID = "X-Correlation-Id";

    // ==================== Errores de Cliente (4xx) ====================

    /**
     * Error de validación - campos requeridos o formato inválido
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponseEnvelope<Void>> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getField() + " " + error.getDefaultMessage())
                .orElse("Error de validación");

        log.warn("Validation error: {}", message);
        return buildErrorResponse("VALIDATION_ERROR", message, HttpStatus.BAD_REQUEST, request);
    }

    /**
     * Recurso no encontrado
     * Crear: public class ResourceNotFoundException extends RuntimeException { ... }
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponseEnvelope<Void>> handleNotFound(
            ResourceNotFoundException ex,
            HttpServletRequest request) {

        log.warn("Resource not found: {}", ex.getMessage());
        return buildErrorResponse("NOT_FOUND", ex.getMessage(), HttpStatus.NOT_FOUND, request);
    }

    /**
     * Conflicto (ej: recurso duplicado)
     * Crear: public class ConflictException extends RuntimeException { ... }
     */
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiResponseEnvelope<Void>> handleConflict(
            ConflictException ex,
            HttpServletRequest request) {

        log.warn("Conflict: {}", ex.getMessage());
        return buildErrorResponse("CONFLICT", ex.getMessage(), HttpStatus.CONFLICT, request);
    }

    // ==================== Errores de Autenticación (401) ====================

    /**
     * Token inválido o expirado
     * Crear: public class TokenInvalidException extends RuntimeException { ... }
     */
    @ExceptionHandler(TokenInvalidException.class)
    public ResponseEntity<ApiResponseEnvelope<Void>> handleTokenInvalid(
            TokenInvalidException ex,
            HttpServletRequest request) {

        log.warn("Invalid token: {}", ex.getMessage());
        return buildErrorResponse("TOKEN_INVALID", ex.getMessage(), HttpStatus.UNAUTHORIZED, request);
    }

    // ==================== Errores de Servidor (5xx) ====================

    /**
     * Error interno no esperado (catch-all)
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponseEnvelope<Void>> handleUnexpected(
            Exception ex,
            HttpServletRequest request) {

        String correlationId = getCorrelationId(request);
        log.error("Unexpected error [correlationId={}]: {}", correlationId, ex.getMessage(), ex);

        return buildErrorResponse(
            "INTERNAL_ERROR",
            "Error interno del servidor",
            HttpStatus.INTERNAL_SERVER_ERROR,
            request
        );
    }

    // ==================== Helper Methods ====================

    private ResponseEntity<ApiResponseEnvelope<Void>> buildErrorResponse(
            String errorCode,
            String message,
            HttpStatus status,
            HttpServletRequest request) {

        String correlationId = getCorrelationId(request);

        ErrorResponse error = new ErrorResponse(
            errorCode,
            message,
            correlationId,
            Instant.now()
        );

        ApiResponseEnvelope<Void> envelope = ApiResponseEnvelope.error(error);
        envelope.getMeta().setCorrelationId(correlationId);

        return ResponseEntity.status(status).body(envelope);
    }

    private String getCorrelationId(HttpServletRequest request) {
        String correlationId = request.getHeader(HEADER_CORRELATION_ID);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }
        return correlationId;
    }

    // ==================== Excepciones Placeholder ====================
    // Crear estas clases en el paquete exception del proyecto:

    public static class ResourceNotFoundException extends RuntimeException {
        public ResourceNotFoundException(String message) {
            super(message);
        }
    }

    public static class ConflictException extends RuntimeException {
        public ConflictException(String message) {
            super(message);
        }
    }

    public static class TokenInvalidException extends RuntimeException {
        public TokenInvalidException(String message) {
            super(message);
        }
    }
}
