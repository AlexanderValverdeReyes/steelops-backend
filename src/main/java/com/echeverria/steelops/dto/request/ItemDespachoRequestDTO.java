package com.echeverria.steelops.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemDespachoRequestDTO {

    @NotNull(message = "El ID del lote a despachar es obligatorio")
    private Long loteId;

    @NotNull(message = "La longitud a retirar es obligatoria")
    @Positive(message = "La longitud a retirar debe ser mayor a 0 metros")
    private Double longitudRetiradaM;

    private Double pesoRetiradoKg;
}
