package com.portafolio.apibalanceo.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.validation.FieldError;

import java.util.HashMap;
import java.util.Map;

// Esta anotación le indica a Spring que esta clase maneja excepciones para todos los Controllers.
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Maneja la excepción lanzada cuando la validación de un @RequestBody falla (@Valid).
     * @param ex La excepción MethodArgumentNotValidException.
     * @return Una respuesta HTTP 400 Bad Request con los detalles de los errores.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleValidationExceptions(MethodArgumentNotValidException ex) {

        // Creamos un mapa para almacenar el campo y el mensaje de error asociado.
        Map<String, String> errors = new HashMap<>();

        // Recorremos todos los errores de validación
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        // Devolvemos el mapa de errores con el código 400 Bad Request
        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

    /**
     * Maneja excepciones de lógica de negocio (ej. Elemento no encontrado, lanzado en BalanceServiceImpl).
     * @param ex La excepción IllegalArgumentException.
     * @return Una respuesta HTTP 400 Bad Request con el mensaje del error.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    // NOTA: Otros errores (Circuit Breaker, 500 Internos) se manejan por Spring o son un 500.
}