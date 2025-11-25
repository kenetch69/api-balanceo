package com.portafolio.apibalanceo.application;

import com.portafolio.apibalanceo.domain.dto.BalanceRequest;
import com.portafolio.apibalanceo.domain.dto.BalanceResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.UUID;

@Service
public class BalanceServiceImpl implements BalanceService {

    // Nombre del Circuit Breaker definido en application.properties
    private static final String STOICH_ENGINE_CB = "stoichEngine";

    @Override
    // [1] Aplica el Circuit Breaker y define el método de fallback si falla.
    @CircuitBreaker(name = STOICH_ENGINE_CB, fallbackMethod = "balanceFallback")
    public BalanceResponse balance(BalanceRequest request) {

        // --- SIMULACIÓN DEL ERROR PARA PRUEBAS ---
        // Descomenta la siguiente línea para forzar un fallo y probar el Circuit Breaker
        // if (Math.random() > 0.5) throw new RuntimeException("Fallo de conexión al Motor de Cálculo");

        // ** INTEGRACIÓN PENDIENTE: Llamada al Stoichiometry-Engine **

        // Lógica de éxito simulada
        String balanced = "Simulación Exitosa: 2" + request.equation().replace("->", " -> ") + " (balanceado)";

        return new BalanceResponse(
                UUID.randomUUID(),
                request.equation(),
                balanced,
                Instant.now(),
                "SUCCESS"
        );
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