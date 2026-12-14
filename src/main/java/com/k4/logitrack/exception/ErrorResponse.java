package com.k4.logitrack.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Formato unico de todas las respuestas de error de la API.
 * errores solo aparece cuando fallan validaciones de campos (400).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String errorCode,
        String message,
        String path,
        Map<String, String> errores
) {
    //Arma la respuesta de error
    public static ErrorResponse of(int status, String errorCode, String message, String path) {
        return new ErrorResponse(LocalDateTime.now(), status, errorCode, message, path, null);
    }
}
