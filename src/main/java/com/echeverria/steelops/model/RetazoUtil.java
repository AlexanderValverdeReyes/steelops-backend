package com.echeverria.steelops.model;

import com.echeverria.steelops.model.enums.EstadoRetazo;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "retazos_utiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RetazoUtil {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String codigoHijo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "lote_padre_id", nullable = false)
    private LoteInventario lotePadre;

    @Column(nullable = false, length = 50)
    private String coladaOriginal;

    @Column(nullable = false, length = 120)
    private String tipoPerfil;

    @Column(nullable = false, length = 60)
    private String normaAstm;

    @Column(nullable = false)
    private Double longitudRemanenteM;

    @Column(nullable = false)
    private Double pesoEstimadoKg;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoRetazo estado;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ot_asignada_id")
    private OrdenTrabajo otAsignada;

    @Column(nullable = false)
    private LocalDateTime fechaGeneracion;
}
