package com.echeverria.steelops.controller;

import com.echeverria.steelops.dto.response.LoteInventarioResponseDTO;
import com.echeverria.steelops.model.enums.EstadoQa;
import com.echeverria.steelops.service.InventarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inventario")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@Tag(name = "4. Módulo Inventario de Patio", description = "Consulta multicriterio de lotes estructurales y exportación CSV")
public class InventarioController {

    private final InventarioService inventarioService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Consultar inventario de acero con filtros opcionales de búsqueda, ubicación y estado QA")
    public ResponseEntity<List<LoteInventarioResponseDTO>> listarInventario(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String ubicacion,
            @RequestParam(required = false) EstadoQa estadoQa) {
        return ResponseEntity.ok(inventarioService.listarInventario(search, ubicacion, estadoQa));
    }

    @GetMapping("/exportar-csv")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Exportar y descargar el inventario completo en formato CSV")
    public ResponseEntity<byte[]> exportarCsv() {
        byte[] csvBytes = inventarioService.exportarInventarioCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=inventario_steelops.csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csvBytes);
    }
}
