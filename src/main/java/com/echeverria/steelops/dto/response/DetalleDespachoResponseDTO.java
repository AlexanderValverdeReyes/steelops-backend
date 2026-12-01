package com.echeverria.steelops.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetalleDespachoResponseDTO {
    private Long id;
    private Long loteId;
    private String codigoLote;
    private String tipoPerfil;
    private String normaAstm;
    private String coladaHeatNumber;
    private Double longitudRetiradaM;
    private Double pesoRetiradoKg;
}
