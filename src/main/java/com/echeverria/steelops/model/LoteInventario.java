package com.echeverria.steelops.model;

import com.echeverria.steelops.model.enums.EstadoQa;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "lotes_inventario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoteInventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String codigoLote;

    @Column(nullable = false, length = 120)
    private String tipoPerfil;

    @Column(nullable = false, length = 60)
    private String normaAstm;

    @Column(nullable = false, length = 50)
    private String coladaHeatNumber;

    @Column(nullable = false)
    private Double longitudInicialM;

    @Column(nullable = false)
    private Double longitudDisponibleM;

    @Column(nullable = false)
    private Double pesoInicialKg;

    @Column(nullable = false)
    private Double pesoDisponibleKg;

    @Column(nullable = false, length = 80)
    private String ubicacionPatio;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoQa estadoQa;

    @Column(nullable = false)
    @Builder.Default
    private Boolean mtrAdjunto = false;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "importacion_id")
    private Importacion importacion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ot_asignada_id")
    private OrdenTrabajo otAsignada;
}
