package com.portafolio.apibalanceo.application;

import com.portafolio.apibalanceo.domain.model.ChemicalFormula;
import java.util.List;

public interface EquationParserService {
    /**
     * Analiza una ecuación química no balanceada y la separa en Reactivos y Productos.
     * @param equation La cadena de entrada (ej: "Fe2O3 + C -> Fe + CO2").
     * @return Una lista de listas: [[Reactivos], [Productos]].
     */
    List<List<ChemicalFormula>> parse(String equation);
}