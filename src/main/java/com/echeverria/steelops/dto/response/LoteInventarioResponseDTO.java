package com.echeverria.steelops.dto.response;

import com.echeverria.steelops.model.enums.EstadoQa;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoteInventarioResponseDTO {
    private Long id;
    private String codigoLote;
    private String tipoPerfil;
    private String normaAstm;
    private String coladaHeatNumber;
    private Double longitudInicialM;
    private Double longitudDisponibleM;
    private Double pesoInicialKg;
    private Double pesoDisponibleKg;
    private String ubicacionPatio;
    private EstadoQa estadoQa;
    private Boolean mtrAdjunto;
    private Long importacionId;
    private String codigoImp;
    private Long otAsignadaId;
    private String codigoOtAsignada;
    private String nombreProyectoOt;
}
