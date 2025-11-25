package com.portafolio.apibalanceo.domain.model;

import java.util.List;

// Representa una molécula o compuesto (ej: H2SO4)
public record ChemicalFormula(
        String formulaString,         // La cadena original (ej: "Fe2O3")
        List<ChemicalTerm> terms,     // La lista de elementos y sus cuentas
        int coefficient               // El coeficiente estequiométrico (si lo hubiera, por ahora 1)
) {
    // Constructor de conveniencia, por defecto el coeficiente es 1
    public ChemicalFormula(String formulaString, List<ChemicalTerm> terms) {
        this(formulaString, terms, 1);
    }
}