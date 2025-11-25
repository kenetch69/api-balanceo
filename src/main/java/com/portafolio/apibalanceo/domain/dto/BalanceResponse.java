package com.portafolio.apibalanceo.domain.dto;

import java.time.Instant;
import java.util.UUID;

public record BalanceResponse(
        UUID id,
        String originalEquation,
        String balancedEquation,
        Instant timestamp,
        String status
) {}
