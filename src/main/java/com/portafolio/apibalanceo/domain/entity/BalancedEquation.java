package com.portafolio.apibalanceo.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "balanced_equation")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BalancedEquation {

    @Id
    @GeneratedValue(generator = "uuid2")
    @org.hibernate.annotations.GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "unbalanced_equation", nullable = false, length = 255)
    private String unbalancedEquation;

    @Column(name = "balanced_equation", nullable = false, length = 512)
    private String balancedEquation;

    // Annotation de Hibernate para autogenerar la marca de tiempo al crear el registro
    @CreationTimestamp
    @Column(name = "created_at", updatable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant createdAt;
}