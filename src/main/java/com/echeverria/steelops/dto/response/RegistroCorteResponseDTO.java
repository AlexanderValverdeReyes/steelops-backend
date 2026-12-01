package com.echeverria.steelops.dto.response;

import com.echeverria.steelops.model.enums.TipoSobrante;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistroCorteResponseDTO {
    private Long id;
    private Long loteOrigenId;
    private String codigoLoteOrigen;
    private String coladaHeatNumber;
    private Long otDestinoId;
    private String codigoOtDestino;
    private String nombreProyectoOt;
    private Double longitudRequeridaM;
    private Double sobranteM;
    private TipoSobrante tipoSobrante;
    private Double scrapGeneradoKg;
    private RetazoUtilResponseDTO retazoGenerado;
    private String ejecutadoPor;
    private LocalDateTime fechaCorte;
    private String mensajeResultado;
}
