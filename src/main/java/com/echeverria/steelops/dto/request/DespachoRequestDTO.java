package com.echeverria.steelops.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DespachoRequestDTO {

    @NotNull(message = "El ID de la Orden de Trabajo es obligatorio")
    private Long ordenTrabajoId;

    @NotBlank(message = "El supervisor responsable es obligatorio")
    private String supervisorResponsable;

    private String observaciones;

    @NotEmpty(message = "Debe incluir al menos un lote en el detalle del despacho")
    @Valid
    private List<ItemDespachoRequestDTO> items;
}
