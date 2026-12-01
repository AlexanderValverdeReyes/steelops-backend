package com.echeverria.steelops.dto.response;

import lombok.*;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConfiguracionResponseDTO {
    private Integer diasAlertaAduana;
    private Double longitudMinRetazo;
    private String almacenActivo;
    private String empresaNombre;
    private Map<String, String> parametros;
}
