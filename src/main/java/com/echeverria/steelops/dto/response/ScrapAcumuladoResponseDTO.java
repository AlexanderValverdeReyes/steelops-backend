package com.echeverria.steelops.dto.response;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScrapAcumuladoResponseDTO {
    private Double totalScrapAcumuladoKg;
    private Long cantidadCortesConScrap;
    private Double umbralMinimoRetazoM;
    private List<RegistroCorteResponseDTO> historialCortes;
}
