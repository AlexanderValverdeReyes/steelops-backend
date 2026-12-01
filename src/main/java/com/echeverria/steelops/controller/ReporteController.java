package com.echeverria.steelops.controller;

import com.echeverria.steelops.dto.response.AuditoriaLogResponseDTO;
import com.echeverria.steelops.dto.response.ReporteMetricasResponseDTO;
import com.echeverria.steelops.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reportes")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "7. Módulo Reportes y Auditoría", description = "Métricas operativas de aprovechamiento vs scrap y bitácora completa de auditoría")
public class ReporteController {

    private final ReporteService reporteService;

    @GetMapping("/metricas")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Obtener métricas de eficiencia de acero, promedio de días en aduana y distribución de lotes")
    public ResponseEntity<ReporteMetricasResponseDTO> obtenerMetricas() {
        return ResponseEntity.ok(reporteService.obtenerMetricas());
    }

    @GetMapping("/auditoria")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar bitácora completa de auditoría ordenada descendentemente por fecha y hora")
    public ResponseEntity<List<AuditoriaLogResponseDTO>> listarAuditoria() {
        return ResponseEntity.ok(reporteService.listarAuditoria());
    }
}
