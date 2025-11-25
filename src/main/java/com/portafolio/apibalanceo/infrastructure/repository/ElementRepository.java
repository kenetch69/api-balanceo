package com.portafolio.apibalanceo.infrastructure.repository;

import com.portafolio.apibalanceo.domain.entity.Element;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ElementRepository extends JpaRepository<Element, UUID> {

    /**
     * Custom Query Method: Implementado automáticamente por Spring Data JPA.
     * Es esencial para la lógica de parsing/validación en BalanceServiceImpl.
     * Implementación con Spring Data JPA mitiga la inyección SQL
     * Los IDs mitiga la vulnerabilidad Insecure Direct Object Reference (IDOR)
     * @param simbolo El símbolo químico (ej. "Fe", "O").
     * @return El Elemento si existe.
     */
    Optional<Element> findBySimbolo(String simbolo);

    /**
     * 2. Consulta optimizada para cargar el elemento y sus constantes en UNA SOLA consulta.
     * Patrón: LEFT JOIN FETCH
     * - LEFT JOIN: Incluye el Elemento incluso si no tiene constantes.
     * - FETCH: Le dice a Hibernate que traiga la colección 'constants' inmediatamente (EAGER)
     * en la misma consulta SQL, resolviendo así el problema N+1.
     */
    @Query("SELECT e FROM Element e LEFT JOIN FETCH e.constants WHERE e.simbolo = :simbolo")
    Optional<Element> findBySimboloWithConstants(String simbolo);
}