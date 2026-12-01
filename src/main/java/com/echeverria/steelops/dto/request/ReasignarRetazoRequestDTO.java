package com.echeverria.steelops.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReasignarRetazoRequestDTO {

    @NotNull(message = "El ID de la Orden de Trabajo a asignar es obligatorio")
    private Long otAsignadaId;

    private String usuarioResponsable;
}
