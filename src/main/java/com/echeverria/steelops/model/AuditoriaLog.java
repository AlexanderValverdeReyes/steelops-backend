package com.echeverria.steelops.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditoriaLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String usuario;

    @Column(nullable = false, length = 80)
    private String modulo;

    @Column(nullable = false, length = 120)
    private String accion;

    @Column(nullable = false, length = 600)
    private String detalle;

    @Column(nullable = false)
    private LocalDateTime fechaHora;
}
