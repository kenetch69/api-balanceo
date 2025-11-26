package com.portafolio.apibalanceo.application;

import com.portafolio.apibalanceo.domain.dto.BalanceRequest;
import com.portafolio.apibalanceo.domain.dto.BalanceResponse;
import com.portafolio.apibalanceo.domain.entity.BalancedEquation;
import com.portafolio.apibalanceo.domain.model.ChemicalFormula;
import com.portafolio.apibalanceo.domain.model.ChemicalTerm;
import com.portafolio.apibalanceo.domain.mapper.EquationMapper;
import com.portafolio.apibalanceo.infrastructure.client.StoichiometryEngineFeignClient;
import com.portafolio.apibalanceo.infrastructure.repository.BalancedEquationRepository;
import com.portafolio.apibalanceo.infrastructure.repository.ElementRepository; // Importación Necesaria
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class BalanceServiceImpl implements BalanceService {

    private static final String STOICH_ENGINE_CB = "stoichEngine";

    private final BalancedEquationRepository equationRepository;
    private final ElementRepository elementRepository; // Repositorio de Elementos
    private final EquationMapper equationMapper;
    private final EquationParserService parserService;
    private final StoichiometryEngineFeignClient engineClient;

    // Inyección de todas las dependencias
    public BalanceServiceImpl(BalancedEquationRepository equationRepository,
                              ElementRepository elementRepository,
                              EquationMapper equationMapper,
                              EquationParserService parserService,
                              StoichiometryEngineFeignClient engineClient) {
        this.equationRepository = equationRepository;
        this.elementRepository = elementRepository;
        this.equationMapper = equationMapper;
        this.parserService = parserService;
        this.engineClient = engineClient;
    }

    @Override
    @Transactional // 1. CRUCIAL: Asegura la integridad del dato (COMMIT/ROLLBACK)
    @CircuitBreaker(name = STOICH_ENGINE_CB, fallbackMethod = "balanceFallback") // 2. Resiliencia Externa
    public BalanceResponse balance(BalanceRequest request) {

        // --- 1. PARSEO Y OBTENCIÓN DE SÍMBOLOS ---
        // parsedEquation: [[Reactivos], [Productos]]
        List<List<ChemicalFormula>> parsedEquation = parserService.parse(request.equation());

        // Obtener la lista única de todos los símbolos de elementos presentes en la ecuación
        Set<String> uniqueSymbols = extractUniqueSymbols(parsedEquation);

        // --- 2. VALIDACIÓN DE LA BASE DE DATOS (ElementRepository) ---
        // Uso del Repositorio para buscar cada símbolo
        for (String symbol : uniqueSymbols) {
            // Usamos findBySimbolo() (el rápido) porque SÓLO necesitamos verificar existencia
            if (elementRepository.findBySimbolo(symbol).isEmpty()) {
                // Si encontramos un símbolo inválido, lanzamos una excepción
                throw new IllegalArgumentException("Símbolo químico no válido o desconocido: " + symbol);
            }
        }

        // --- 3. LLAMADA AL MOTOR ESTEQUIOMÉTRICO (Simulación de Lógica Externa) ---
        // Llama al microservicio externo a través de la interfaz Feign
        String balancedResult = engineClient.calculateBalance(parsedEquation); // <-- Uso más limpio

        // --- 4. AUDITORÍA Y PERSISTENCIA (BalancedEquationRepository) ---
        BalancedEquation auditEntry = BalancedEquation.builder()
                .unbalancedEquation(request.equation())
                .balancedEquation(balancedResult)
                .build();

        // 5. El .save() se hace aquí, pero el COMMIT sucede al final del método (gracias a @Transactional)
        equationRepository.save(auditEntry);

        // --- 6. DTO MAPPING Y RESPUESTA (EquationMapper) ---
        // 6. Mitigación de Filtración de Datos: Convertir la Entidad a DTO de respuesta.
        return equationMapper.toResponse(auditEntry);
    }
    /**
     * Extrae todos los símbolos únicos de la estructura de la ecuación parseada.
     */
    private Set<String> extractUniqueSymbols(List<List<ChemicalFormula>> parsedEquation) {
        Set<String> symbols = new HashSet<>();

        // Iterar sobre Reactivos y Productos
        for (List<ChemicalFormula> side : parsedEquation) {
            // Iterar sobre cada fórmula (ej: Fe2O3)
            for (ChemicalFormula formula : side) {
                // Iterar sobre cada término (ej: Fe, O)
                for (ChemicalTerm term : formula.terms()) {
                    symbols.add(term.elementSymbol());
                }
            }
        }
        return symbols;
    }

    /**
     * [2] Método de Fallback (Respuesta de Respaldo)
     * * Se ejecuta automáticamente cuando el Circuit Breaker está ABIERTO
     * o cuando la llamada principal falla.
     * * @param request La solicitud original del cliente.
     * @param throwable La excepción que causó el fallo.
     * @return Una respuesta de error controlada.
     */
    public BalanceResponse balanceFallback(BalanceRequest request, Throwable throwable) {

        // Registra el fallo para que el equipo de operaciones pueda investigarlo
        System.err.println("FALLO DETECTADO por Circuit Breaker (" + STOICH_ENGINE_CB + "): " + throwable.getMessage());

        String errorMsg = "Servicio de Balanceo temporalmente no disponible (Falló el Motor de Cálculo). Intente más tarde.";

        return new BalanceResponse(
                null, // No se genera ID
                request.equation(),
                null, // No hay resultado balanceado
                Instant.now(),
                "ERROR: SERVICE_UNAVAILABLE" // Estado de fallo explícito
        );
    }
}