package com.portafolio.apibalanceo.domain.mapper;

import com.portafolio.apibalanceo.domain.dto.BalanceResponse;
import com.portafolio.apibalanceo.domain.entity.BalancedEquation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

// Le dice a MapStruct que genere código para este mapper
@Mapper(componentModel = "spring")
public interface EquationMapper {

    // Instancia para usar sin inyección de Spring (opcional)
    EquationMapper INSTANCE = Mappers.getMapper(EquationMapper.class);

    /**
     * Mapea la Entidad de la DB (BalancedEquation) a nuestro DTO externo (BalanceResponse).
     * Esto oculta cualquier detalle interno de la Entidad que no sea necesario.
     */
    @Mapping(target = "id", source = "id")
    @Mapping(target = "originalEquation", source = "unbalancedEquation")
    @Mapping(target = "balancedEquation", source = "balancedEquation")
    @Mapping(target = "timestamp", source = "createdAt")
    @Mapping(target = "status", constant = "SUCCESS") // Fija un valor constante
    BalanceResponse toResponse(BalancedEquation entity);
}