package com.echeverria.steelops.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EjecutarCorteRequestDTO {

    @NotNull(message = "El ID del lote de origen es obligatorio")
    private Long loteId;

    @NotNull(message = "El ID de la Orden de Trabajo de destino es obligatorio")
    private Long otDestinoId;

    @NotNull(message = "La longitud requerida de corte es obligatoria")
    @Positive(message = "La longitud requerida debe ser mayor a 0 metros")
    private Double longitudRequeridaM;

    private String ejecutadoPor;
}
