package com.echeverria.steelops.controller;

import com.echeverria.steelops.dto.response.DashboardResumenResponseDTO;
import com.echeverria.steelops.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@Tag(name = "1. Módulo Dashboard", description = "KPIs en tiempo real, Alertas Reactivas, Mini-Kanban Aduanero y Últimos Movimientos")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/resumen")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Obtener resumen ejecutivo del Dashboard de Patio y Aduanas")
    public ResponseEntity<DashboardResumenResponseDTO> obtenerResumen() {
        return ResponseEntity.ok(dashboardService.obtenerResumenDashboard());
    }
}
