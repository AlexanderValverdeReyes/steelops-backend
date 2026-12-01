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
public class ConfiguracionUpdateRequestDTO {

    @NotNull(message = "El umbral de días de alerta en aduana es obligatorio")
    @Positive(message = "El umbral de días en aduana debe ser mayor a cero")
    private Integer diasAlertaAduana;

    @NotNull(message = "La longitud mínima de retazo útil es obligatoria")
    @Positive(message = "La longitud mínima de retazo útil debe ser mayor a cero")
    private Double longitudMinRetazo;

    @NotBlank(message = "El nombre del almacén activo es obligatorio")
    private String almacenActivo;

    @NotBlank(message = "El nombre de la empresa es obligatorio")
    private String empresaNombre;
}
