package com.echeverria.steelops.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ImportacionRequestDTO {

    private String codigoImp;

    @NotBlank(message = "El proveedor es obligatorio")
    private String proveedor;

    @NotBlank(message = "El país de origen es obligatorio")
    private String paisOrigen;

    @NotBlank(message = "El tipo de material es obligatorio")
    private String tipoMaterial;

    @NotBlank(message = "La norma ASTM es obligatoria")
    private String normaAstm;

    @NotNull(message = "El tonelaje es obligatorio")
    @Positive(message = "El tonelaje debe ser mayor a cero")
    private Double toneladas;

    private Integer diasEnPuerto;

    private String dua;

    private String bl;

    @NotBlank(message = "El Incoterm (CIF, FOB, CFR) es obligatorio")
    private String incoterm;
}
