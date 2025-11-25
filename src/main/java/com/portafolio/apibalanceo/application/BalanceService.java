package com.portafolio.apibalanceo.application;

import com.portafolio.apibalanceo.domain.dto.BalanceRequest;
import com.portafolio.apibalanceo.domain.dto.BalanceResponse;

public interface BalanceService {
    BalanceResponse balance(BalanceRequest request);
}