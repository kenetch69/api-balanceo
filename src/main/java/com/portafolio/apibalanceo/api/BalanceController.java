package com.portafolio.apibalanceo.api;

import com.portafolio.apibalanceo.application.BalanceService;
import com.portafolio.apibalanceo.application.RateLimitService;
import com.portafolio.apibalanceo.domain.dto.BalanceRequest;
import com.portafolio.apibalanceo.domain.dto.BalanceResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1") // Prefijo base para todos los endpoints de esta versión
public class BalanceController {

    private final BalanceService balanceService;
    private final RateLimitService rateLimitService;

    // Inyección del BalanceService (Capa de Aplicación)
    public BalanceController(BalanceService balanceService, RateLimitService rateLimitService) {
        this.balanceService = balanceService;
        this.rateLimitService = rateLimitService;
    }

    /**
     * Endpoint principal para solicitar el balanceo de una ecuación.
     * Patrón de diseño: POST para crear un registro (auditoría) y obtener un resultado.
     * URL: /api/v1/balance
     */
    @PostMapping("/balance")
    public ResponseEntity<?> balanceEquation(@Valid @RequestBody BalanceRequest request, Authentication authentication) {
        String username = authentication.getName();
        if (!rateLimitService.tryConsume("balance:" + username, 1)) {
            return ResponseEntity.status(429)
                    .body(Map.of("error", "Rate limit exceeded"));
        }

        // [2] LLAMADA A LA LÓGICA DE NEGOCIO: La Capa de Aplicación ejecuta el pipeline.
        BalanceResponse response = balanceService.balance(request);

        // [3] RESPUESTA: Retorna 200 OK con el DTO de respuesta.
        return ResponseEntity.ok(response);
    }
}