package com.portafolio.apibalanceo.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "thermodynamic_constant")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class ThermodynamicConstant {

    @Id
    // Le indica a Hibernate que use el valor UUID generado por la base de datos (uuid_generate_v4())
    @GeneratedValue(generator = "uuid2")
    @org.hibernate.annotations.GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    // Columna para el tipo de constante (ej. 'ENTHALPY_FORMATION')
    @Column(name = "type", nullable = false, length = 50)
    private String type;

    // Usamos BigDecimal para alta precisión en valores numéricos
    @Column(name = "value", precision = 12, scale = 4)
    private BigDecimal value;

    @Column(name = "units", length = 20)
    private String units;

    // Relación Muchos a Uno con Element. Mapea la FK 'element_id'.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "element_id", nullable = false)
    @ToString.Exclude // Evita la recursión infinita en el toString()
    private Element element;
}