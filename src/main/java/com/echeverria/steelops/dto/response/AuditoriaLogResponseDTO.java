package com.echeverria.steelops.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditoriaLogResponseDTO {
    private Long id;
    private String usuario;
    private String modulo;
    private String accion;
    private String detalle;
    private LocalDateTime fechaHora;
}
