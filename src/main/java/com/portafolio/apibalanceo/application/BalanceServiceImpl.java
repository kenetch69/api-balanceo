package com.portafolio.apibalanceo.application;

import com.portafolio.apibalanceo.domain.dto.BalanceRequest;
import com.portafolio.apibalanceo.domain.dto.BalanceResponse;
import com.portafolio.apibalanceo.domain.entity.BalancedEquation; // Importamos la Entidad
import com.portafolio.apibalanceo.infrastructure.repository.BalancedEquationRepository; // Nuevo Repositorio
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // <-- CRUCIAL

import java.time.Instant;

import com.portafolio.apibalanceo.domain.mapper.EquationMapper; // <-- El nuevo Mapper
import com.portafolio.apibalanceo.domain.entity.BalancedEquation;

@Service
public class BalanceServiceImpl implements BalanceService {

    // Nombre del Circuit Breaker definido en application.properties
    private static final String STOICH_ENGINE_CB = "stoichEngine";

    private final BalancedEquationRepository equationRepository;
    // Asumimos que ElementRepository también está inyectado

    private final EquationMapper equationMapper;
    // Constructor para inyección de dependencias
    public BalanceServiceImpl(BalancedEquationRepository equationRepository, EquationMapper equationMapper) {
        this.equationRepository = equationRepository;
        this.equationMapper = equationMapper;
    }

    @Override
    // [1] Habilita el control transaccional
    @Transactional
    // [2] Mantiene el Circuit Breaker para Resiliencia
    @CircuitBreaker(name = STOICH_ENGINE_CB, fallbackMethod = "balanceFallback")
    public BalanceResponse balance(BalanceRequest request) {

        // --- 1. Lógica de Negocio y Llamada al Motor (Simulación) ---
        // Aquí iría la lógica de validación de elementos con ElementRepository

        // Simulamos un resultado exitoso del motor de cálculo
        String balancedResult = "Simulación Exitosa: 2" + request.equation().replace("->", " -> ") + " (balanceado)";

        // --- 2. Creación del objeto de Auditoría ---
        BalancedEquation auditEntry = BalancedEquation.builder()
                .unbalancedEquation(request.equation())
                .balancedEquation(balancedResult)
                .build();

        // --- 3. PERSISTENCIA: Se guarda el registro ---
        equationRepository.save(auditEntry);
        // NOTA: La inserción se hace AHORA, pero se CONFIRMA solo al terminar el método.

        // --- 4. Construir DTO de Respuesta ---
        // Mapeo a DTO (Mitigación de Filtración de Datos)
        // La entidad (auditEntry) se convierte en el objeto BalanceResponse.
        return equationMapper.toResponse(auditEntry);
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