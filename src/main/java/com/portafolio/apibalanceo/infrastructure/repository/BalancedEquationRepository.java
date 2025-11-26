package com.portafolio.apibalanceo.infrastructure.repository;

import com.portafolio.apibalanceo.domain.entity.BalancedEquation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BalancedEquationRepository extends JpaRepository<BalancedEquation, UUID> {
    // Spring Data JPA ya proporciona los métodos save(), findById(), etc.
}