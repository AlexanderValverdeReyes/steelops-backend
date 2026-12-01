package com.echeverria.steelops.dto.response;

import com.echeverria.steelops.model.enums.EstadoAduanero;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ImportacionResponseDTO {
    private Long id;
    private String codigoImp;
    private String proveedor;
    private String paisOrigen;
    private String tipoMaterial;
    private String normaAstm;
    private Double toneladas;
    private EstadoAduanero estadoAduanero;
    private Integer diasEnPuerto;
    private String dua;
    private String bl;
    private String incoterm;
    private LocalDateTime fechaRegistro;
    private boolean enRiesgoDemora;
}
