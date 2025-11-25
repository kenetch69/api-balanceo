package com.portafolio.apibalanceo.domain.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

// Representa un elemento y la cantidad de átomos en una fórmula.
public record ChemicalTerm(
        @NotBlank String elementSymbol, // Ej: "Fe", "O"
        @Min(1) int count              // Ej: 2 (en Fe2) o 3 (en O3)
) { }
