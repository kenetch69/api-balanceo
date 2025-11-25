package com.portafolio.apibalanceo.api;

import com.portafolio.apibalanceo.application.BalanceService;
import com.portafolio.apibalanceo.domain.dto.BalanceRequest;
import com.portafolio.apibalanceo.domain.dto.BalanceResponse;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/balance")
public class BalanceController {

    private final BalanceService balanceService;

    public BalanceController(BalanceService balanceService) {
        this.balanceService = balanceService;
    }

    @PostMapping
    public ResponseEntity<BalanceResponse> balanceEquation(@Valid @RequestBody BalanceRequest request) {

        // 1. Invierte la dependencia y llama a la lógica de negocio
        BalanceResponse response = balanceService.balance(request);

        // 2. Devuelve la respuesta HTTP estandar
        return ResponseEntity.ok(response);
    }
}