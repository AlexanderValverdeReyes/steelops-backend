package com.echeverria.steelops.dto.response;

import com.echeverria.steelops.model.enums.EstadoAduanero;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpedienteImportacionResponseDTO {
    private Long importacionId;
    private String codigoImp;
    private String proveedor;
    private String paisOrigen;
    private String tipoMaterial;
    private String normaAstm;
    private Double toneladas;
    private EstadoAduanero estadoAduanero;
    private String incoterm;
    private String dua;
    private String bl;
    private String packingList;
    private String facturaCif;
    private Double valorEstimadoUsd;
    private String puertoDestino;
    private String agenteAduanal;
    private List<String> checklistDocumental;
}
