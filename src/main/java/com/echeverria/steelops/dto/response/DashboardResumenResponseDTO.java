package com.echeverria.steelops.dto.response;

import lombok.*;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardResumenResponseDTO {
    private Double tonelajeTransito;
    private Double tonelajeAduanaRiesgo;
    private Double stockLiberadoKg;
    private Double metrosRetazosUtiles;
    private List<String> alertasReactivas;
    private Map<String, Object> miniKanban;
    private List<AuditoriaLogResponseDTO> ultimosMovimientos;
}
