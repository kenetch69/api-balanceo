package com.portafolio.apibalanceo.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

// DTO de entrada para la solicitud de balanceo
public record BalanceRequest(
        @NotBlank(message = "La ecuación no puede estar vacía")

        // 1. Mitigación de Inyección: Solo permite caracteres alfanuméricos, +, -, >, (, ) y espacios.
        @Pattern(regexp = "^[a-zA-Z0-9+\\->()\\s]*$",
                message = "La ecuación contiene caracteres no permitidos. Solo se permiten letras, números, +, -, ->, (, ) y espacios.")

        // 2. Validación de Formato: Asegura la estructura R -> P (Debe haber al menos un carácter antes y después de ->)
        @Pattern(regexp = "^.+->.+$",
                message = "El formato de la ecuación es inválido. Use 'Reactivos -> Productos'.")
        String equation
) {}
