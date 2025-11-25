package com.portafolio.apibalanceo.application;

import com.portafolio.apibalanceo.domain.model.ChemicalFormula;
import com.portafolio.apibalanceo.domain.model.ChemicalTerm;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class EquationParserServiceImpl implements EquationParserService {

    // Regex para identificar elementos y subíndices (ej: Fe2 o O3)
    // Captura: (Elemento) y (Subíndice)
    private static final Pattern FORMULA_PATTERN = Pattern.compile("([A-Z][a-z]*)(\\d*)");

    @Override
    public List<List<ChemicalFormula>> parse(String equation) {
        // 1. Limpiar y separar Reactivos de Productos
        String cleanEquation = equation.replaceAll("\\s+", ""); // Eliminar espacios
        String[] parts = cleanEquation.split("->");

        if (parts.length != 2) {
            throw new IllegalArgumentException("El formato de la ecuación es incorrecto. Debe contener '->'.");
        }

        // 2. Procesar Reactivos y Productos
        List<ChemicalFormula> reactants = parseSide(parts[0]);
        List<ChemicalFormula> products = parseSide(parts[1]);

        return List.of(reactants, products);
    }

    /**
     * Analiza un lado de la ecuación (Reactivos o Productos)
     */
    private List<ChemicalFormula> parseSide(String side) {
        // Separa los compuestos por el símbolo '+'
        return Arrays.stream(side.split("\\+"))
                .map(this::parseFormula) // Mapea cada compuesto a un objeto ChemicalFormula
                .collect(Collectors.toList());
    }

    /**
     * Analiza una fórmula química individual (ej: Fe2O3) y extrae sus términos.
     */
    private ChemicalFormula parseFormula(String formulaString) {

        List<ChemicalTerm> terms = parseTerms(formulaString);

        if (terms.isEmpty()) {
            throw new IllegalArgumentException("La fórmula '" + formulaString + "' no contiene elementos válidos.");
        }

        // Asumimos un coeficiente de 1, el motor de cálculo lo ajustará.
        return new ChemicalFormula(formulaString, terms);
    }

    /**
     * Usa Regex para extraer los elementos y sus cuentas.
     */
    private List<ChemicalTerm> parseTerms(String formulaString) {
        Matcher matcher = FORMULA_PATTERN.matcher(formulaString);
        List<ChemicalTerm> terms = new java.util.ArrayList<>();

        while (matcher.find()) {
            String elementSymbol = matcher.group(1);
            String countString = matcher.group(2);

            // Si el subíndice está vacío (ej: 'C'), el conteo es 1
            int count = countString.isEmpty() ? 1 : Integer.parseInt(countString);

            terms.add(new ChemicalTerm(elementSymbol, count));
        }
        return terms;
    }
}