package com.portafolio.apibalanceo.infrastructure.client;

import com.portafolio.apibalanceo.domain.model.ChemicalFormula;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

// [1] Define la URL y el nombre del servicio
@FeignClient(name = "stoichiometry-engine", url = "${stoichiometry-engine.url:http://localhost:8081}")
public interface StoichiometryEngineFeignClient {

    // [2] Define la firma del método HTTP externo
    /**
     * Llama al microservicio Stoichiometry-Engine para balancear la ecuación.
     * @param parsedEquation La estructura de la ecuación a balancear.
     * @return El resultado balanceado (string).
     */
    @PostMapping("/api/v1/calculate")
    String calculateBalance(@RequestBody List<List<ChemicalFormula>> parsedEquation);
}