package com.echeverria.steelops.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrdenTrabajoResponseDTO {
    private Long id;
    private String codigoOt;
    private String nombreProyecto;
    private String cliente;
    private String estado;
}
