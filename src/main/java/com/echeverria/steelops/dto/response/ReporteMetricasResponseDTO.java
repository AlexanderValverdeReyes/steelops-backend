package com.echeverria.steelops.dto.response;

import lombok.*;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReporteMetricasResponseDTO {
    private Double kgAprovechados;
    private Double kgScrap;
    private Double kgRetazosUtiles;
    private Double porcentajeEficiencia;
    private Double diasPromedioAduana;
    private Map<String, Long> totalLotesPorEstado;
    private Map<String, Double> toneladasPorEstadoAduanero;
    private Long totalDespachosEmitidos;
}
