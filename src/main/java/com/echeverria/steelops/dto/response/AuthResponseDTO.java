package com.echeverria.steelops.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponseDTO {
    private String token;
    private String username;
    private String nombreCompleto;
    private String cargo;
    private String rol;
}
