package com.portafolio.apibalanceo.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "element")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Element {

    @Id
    @GeneratedValue(generator = "uuid2")
    @org.hibernate.annotations.GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "simbolo", unique = true, nullable = false, length = 3)
    private String simbolo;

    @Column(name = "nombre", nullable = false, length = 50)
    private String nombre;

    @Column(name = "numero_atomico", unique = true, nullable = false)
    private Short numeroAtomico; // SMALLINT en PostgreSQL

    @Column(name = "masa_atomica", precision = 8, scale = 4)
    private BigDecimal masaAtomica;

    // Relación Uno a Muchos con ThermodynamicConstant
    // mappedBy: indica el campo en la clase ThermodynamicConstant que posee la FK.
    @OneToMany(mappedBy = "element", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude // Crucial para prevenir bucles infinitos
    private List<ThermodynamicConstant> constants;
}