package com.echeverria.steelops.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ordenes_trabajo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrdenTrabajo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String codigoOt;

    @Column(nullable = false, length = 160)
    private String nombreProyecto;

    @Column(nullable = false, length = 120)
    private String cliente;

    @Column(nullable = false, length = 40)
    private String estado;
}
