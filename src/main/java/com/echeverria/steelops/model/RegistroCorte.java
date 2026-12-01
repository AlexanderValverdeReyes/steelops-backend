package com.echeverria.steelops.model;

import com.echeverria.steelops.model.enums.TipoSobrante;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "registros_corte")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistroCorte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "lote_origen_id", nullable = false)
    private LoteInventario loteOrigen;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ot_destino_id", nullable = false)
    private OrdenTrabajo otDestino;

    @Column(nullable = false)
    private Double longitudRequeridaM;

    @Column(nullable = false)
    private Double sobranteM;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoSobrante tipoSobrante;

    @Column(nullable = false)
    private Double scrapGeneradoKg;

    @Column(nullable = false, length = 100)
    private String ejecutadoPor;

    @Column(nullable = false)
    private LocalDateTime fechaCorte;
}
