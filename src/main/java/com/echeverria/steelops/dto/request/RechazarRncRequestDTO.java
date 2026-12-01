package com.echeverria.steelops.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RechazarRncRequestDTO {

    @NotBlank(message = "El inspector responsable es obligatorio")
    private String inspectorResponsable;

    @NotBlank(message = "El motivo del Reporte de No Conformidad (RNC) es estrictamente obligatorio")
    private String observacionesRnc;

    private Double carbonoPct;

    private Double manganesoPct;

    private Double limiteFluenciaMpa;
}
