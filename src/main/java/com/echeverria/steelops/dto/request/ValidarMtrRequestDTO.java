package com.echeverria.steelops.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ValidarMtrRequestDTO {

    @NotBlank(message = "El inspector responsable es obligatorio")
    private String inspectorResponsable;

    @NotNull(message = "El porcentaje de carbono (%C) es obligatorio")
    @PositiveOrZero(message = "El porcentaje de carbono debe ser mayor o igual a cero")
    private Double carbonoPct;

    @NotNull(message = "El porcentaje de manganeso (%Mn) es obligatorio")
    @PositiveOrZero(message = "El porcentaje de manganeso debe ser mayor o igual a cero")
    private Double manganesoPct;

    @NotNull(message = "El límite de fluencia (MPa) es obligatorio")
    @Positive(message = "El límite de fluencia debe ser mayor a cero")
    private Double limiteFluenciaMpa;

    private String observaciones;
}
