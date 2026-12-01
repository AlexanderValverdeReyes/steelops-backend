package com.echeverria.steelops.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DespachoResponseDTO {
    private Long id;
    private String codigoVale;
    private Long ordenTrabajoId;
    private String codigoOt;
    private String nombreProyecto;
    private String cliente;
    private String supervisorResponsable;
    private Double pesoTotalKg;
    private String observaciones;
    private LocalDateTime fechaDespacho;
    private List<DetalleDespachoResponseDTO> detalles;
}
