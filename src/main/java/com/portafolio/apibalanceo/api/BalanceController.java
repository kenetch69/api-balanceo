package com.portafolio.apibalanceo.api;

import com.portafolio.apibalanceo.application.BalanceService;
import com.portafolio.apibalanceo.domain.dto.BalanceRequest;
import com.portafolio.apibalanceo.domain.dto.BalanceResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1") // Prefijo base para todos los endpoints de esta versión
public class BalanceController {

    private final BalanceService balanceService;

    // Inyección del BalanceService (Capa de Aplicación)
    public BalanceController(BalanceService balanceService) {
        this.balanceService = balanceService;
    }

    /**
     * Endpoint principal para solicitar el balanceo de una ecuación.
     * Patrón de diseño: POST para crear un registro (auditoría) y obtener un resultado.
     * URL: /api/v1/balance
     */
    @PostMapping("/balance")
    public ResponseEntity<BalanceResponse> balanceEquation(@Valid @RequestBody BalanceRequest request) {


        // [2] LLAMADA A LA LÓGICA DE NEGOCIO: La Capa de Aplicación ejecuta el pipeline.
        BalanceResponse response = balanceService.balance(request);

        // [3] RESPUESTA: Retorna 200 OK con el DTO de respuesta.
        return ResponseEntity.ok(response);
    }
}