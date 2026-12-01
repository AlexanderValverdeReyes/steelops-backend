package com.echeverria.steelops.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "parametros_sistema")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParametroSistema {

    @Id
    @Column(length = 80, nullable = false, unique = true)
    private String clave;

    @Column(nullable = false, length = 250)
    private String valor;

    @Column(length = 250)
    private String descripcion;
}
