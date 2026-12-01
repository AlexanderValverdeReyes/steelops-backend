package com.echeverria.steelops.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "inspecciones_qa_qc")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InspeccionQaQc {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "lote_id", nullable = false, unique = true)
    private LoteInventario lote;

    @Column(nullable = false, length = 120)
    private String inspectorResponsable;

    @Column(nullable = false, length = 30)
    private String resultado;

    private Double carbonoPct;

    private Double manganesoPct;

    private Double limiteFluenciaMpa;

    @Column(length = 500)
    private String observacionesRnc;

    @Column(nullable = false)
    private LocalDateTime fechaInspeccion;
}
