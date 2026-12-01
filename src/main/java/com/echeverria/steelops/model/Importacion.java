package com.echeverria.steelops.model;

import com.echeverria.steelops.model.enums.EstadoAduanero;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "importaciones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Importacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String codigoImp;

    @Column(nullable = false, length = 120)
    private String proveedor;

    @Column(nullable = false, length = 80)
    private String paisOrigen;

    @Column(nullable = false, length = 120)
    private String tipoMaterial;

    @Column(nullable = false, length = 60)
    private String normaAstm;

    @Column(nullable = false)
    private Double toneladas;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private EstadoAduanero estadoAduanero;

    @Column(nullable = false)
    @Builder.Default
    private Integer diasEnPuerto = 0;

    @Column(length = 60)
    private String dua;

    @Column(length = 60)
    private String bl;

    @Column(nullable = false, length = 20)
    private String incoterm;

    @Column(nullable = false)
    private LocalDateTime fechaRegistro;
}
