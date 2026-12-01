package com.echeverria.steelops.dto.response;

import com.echeverria.steelops.model.enums.EstadoRetazo;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RetazoUtilResponseDTO {
    private Long id;
    private String codigoHijo;
    private Long lotePadreId;
    private String codigoLotePadre;
    private String coladaOriginal;
    private String tipoPerfil;
    private String normaAstm;
    private Double longitudRemanenteM;
    private Double pesoEstimadoKg;
    private EstadoRetazo estado;
    private Long otAsignadaId;
    private String codigoOtAsignada;
    private String nombreProyectoOt;
    private LocalDateTime fechaGeneracion;
}
