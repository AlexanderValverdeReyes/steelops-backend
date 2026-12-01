package com.echeverria.steelops.dto.response;

import com.echeverria.steelops.model.enums.EstadoQa;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InspeccionQaQcResponseDTO {
    private Long id;
    private Long loteId;
    private String codigoLote;
    private String tipoPerfil;
    private String normaAstm;
    private String coladaHeatNumber;
    private Double longitudDisponibleM;
    private Double pesoDisponibleKg;
    private String ubicacionPatio;
    private EstadoQa estadoQa;
    private Boolean mtrAdjunto;
    private String inspectorResponsable;
    private String resultado;
    private Double carbonoPct;
    private Double manganesoPct;
    private Double limiteFluenciaMpa;
    private String observacionesRnc;
    private LocalDateTime fechaInspeccion;
}
