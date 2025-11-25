package com.portafolio.apibalanceo.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

// Usamos Record por inmutabilidad (Buena Práctica y SRP)
public record BalanceRequest(
        // Validamos que la cadena no esté vacía.
        @NotBlank(message = "La ecuación no puede estar vacía.")

        // Evitamos inyecciones SQL o XSS limitando los caracteres a química básica
        // (letras, números, '+', '-', '->', '(', ')').
        @Pattern(regexp = "^[a-zA-Z0-9+\\->()\\s]+$",
                message = "La ecuación contiene caracteres no permitidos.")
        String equation
) {
    // Implementación mínima. La lógica de parsing compleja va en el Application Layer.
}
