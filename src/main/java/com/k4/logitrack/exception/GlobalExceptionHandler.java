package com.k4.logitrack.exception;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Manejo global de errores: toda excepcion termina en un JSON con el mismo formato.
 *
 *  400 -> validaciones, JSON mal formado, reglas de negocio (IllegalArgumentException)
 *  401 -> usuario o contrasena incorrectos
 *  403 -> sin permisos, cuenta pendiente o inactiva
 *  404 -> recurso o ruta que no existe
 *  409 -> conflicto con datos existentes (duplicados / registros relacionados)
 *  500 -> cualquier error no controlado
 *
 * Los 401/403 que ocurren ANTES de llegar al controller (sin token, token vencido)
 * los responden RestAuthenticationEntryPoint y RestAccessDeniedHandler del paquete security.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ---------------- 400 ----------------

    //Validaciones de los DTO (@NotNull, @Size, @Min...)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handlerValidaciones(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> errores = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errores.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        ErrorResponse body = new ErrorResponse(LocalDateTime.now(), 400, "VALIDATION_FAILED",
                "Hay campos con errores", request.getRequestURI(), errores);
        return ResponseEntity.badRequest().body(body);
    }

    //Reglas de negocio: stock insuficiente, capacidad superada, estado no valido...
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handlerNegocio(IllegalArgumentException ex, HttpServletRequest request) {
        return respuesta(HttpStatus.BAD_REQUEST, "BUSINESS_RULE", ex.getMessage(), request);
    }

    //JSON incompleto, mal formado o con un enum que no existe
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handlerJsonInvalido(HttpMessageNotReadableException ex, HttpServletRequest request) {
        return respuesta(HttpStatus.BAD_REQUEST, "BAD_REQUEST",
                "El cuerpo de la solicitud no es valido. Revise el formato JSON y los valores enviados", request);
    }

    //Parametro con tipo incorrecto: ?desde=abc  o  /bodegas/xyz
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handlerTipoParametro(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        return respuesta(HttpStatus.BAD_REQUEST, "INVALID_PARAMETER",
                "El valor '" + ex.getValue() + "' no es valido para el parametro '" + ex.getName() + "'", request);
    }

    //Falta un dato obligatorio en la ruta
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handlerParametroFaltante(MissingServletRequestParameterException ex, HttpServletRequest request) {
        return respuesta(HttpStatus.BAD_REQUEST, "MISSING_PARAMETER",
                "Falta el parametro obligatorio '" + ex.getParameterName() + "'", request);
    }

    // ---------------- 401 / 403 ----------------

    //Usuario o contrasena incorrectos
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handlerCredenciales(BadCredentialsException ex, HttpServletRequest request) {
        return respuesta(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", ex.getMessage(), request);
    }

    //Cuenta PENDIENTE o INACTIVA
    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ErrorResponse> handlerCuentaDeshabilitada(DisabledException ex, HttpServletRequest request) {
        return respuesta(HttpStatus.FORBIDDEN, "ACCOUNT_DISABLED", ex.getMessage(), request);
    }

    //@PreAuthorize sin el rol necesario, o una bodega que no es del empleado
    @ExceptionHandler({AccessDeniedException.class, AuthorizationDeniedException.class})
    public ResponseEntity<ErrorResponse> handlerSinPermiso(RuntimeException ex, HttpServletRequest request) {
        String mensaje = ex.getMessage() == null || ex.getMessage().equals("Access Denied")
                ? "No tiene permisos para realizar esta accion"
                : ex.getMessage();
        return respuesta(HttpStatus.FORBIDDEN, "ACCESS_DENIED", mensaje, request);
    }

    // ---------------- 404 ----------------

    //Lo que se busca no existe
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlerNoEncontrado(EntityNotFoundException ex, HttpServletRequest request) {
        return respuesta(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", ex.getMessage(), request);
    }

    //La ruta no existe
    @ExceptionHandler({NoHandlerFoundException.class, NoResourceFoundException.class})
    public ResponseEntity<ErrorResponse> handlerRutaNoExiste(Exception ex, HttpServletRequest request) {
        return respuesta(HttpStatus.NOT_FOUND, "ROUTE_NOT_FOUND", "La ruta no existe o esta incompleta", request);
    }

    //La ruta existe pero no acepta esa accion
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handlerMetodo(HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        return respuesta(HttpStatus.METHOD_NOT_ALLOWED, "METHOD_NOT_ALLOWED",
                "El metodo " + ex.getMethod() + " no esta permitido en esta ruta", request);
    }

    // ---------------- 409 ----------------

    //Ultima defensa si la base de datos rechaza un duplicado o una llave foranea
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handlerIntegridad(DataIntegrityViolationException ex, HttpServletRequest request) {
        return respuesta(HttpStatus.CONFLICT, "DATA_CONFLICT",
                "La operacion entra en conflicto con datos existentes (registro duplicado o en uso)", request);
    }

    // ---------------- 500 ----------------

    //Cualquier otro error inesperado
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handlerGeneral(Exception ex, HttpServletRequest request) {
        log.error("Error no controlado en {}", request.getRequestURI(), ex);
        return respuesta(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR",
                "Error interno del servidor, contacte al administrador", request);
    }

    //Arma la respuesta de error con el mismo formato siempre
    private ResponseEntity<ErrorResponse> respuesta(HttpStatus status, String codigo, String mensaje, HttpServletRequest request) {
        return ResponseEntity.status(status)
                .body(ErrorResponse.of(status.value(), codigo, mensaje, request.getRequestURI()));
    }
}
