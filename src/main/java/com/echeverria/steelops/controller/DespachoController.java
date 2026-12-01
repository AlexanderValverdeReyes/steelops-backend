package com.echeverria.steelops.controller;

import com.echeverria.steelops.dto.request.DespachoRequestDTO;
import com.echeverria.steelops.dto.response.DespachoResponseDTO;
import com.echeverria.steelops.dto.response.OrdenTrabajoResponseDTO;
import com.echeverria.steelops.service.DespachoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "6. Módulo Despachos y Órdenes de Trabajo", description = "Emisión de Vales de Salida hacia obra/taller y descuento automático de stock")
public class DespachoController {

    private final DespachoService despachoService;

    @GetMapping("/ordenes-trabajo")
    @PreAuthorize("hasAnyRole('ADMIN', 'ALMACEN', 'LOGISTICA')")
    @Operation(summary = "Listar Órdenes de Trabajo activas de proyectos estructurales")
    public ResponseEntity<List<OrdenTrabajoResponseDTO>> listarOrdenesTrabajo() {
        return ResponseEntity.ok(despachoService.listarOrdenesTrabajo());
    }

    @GetMapping("/despachos")
    @PreAuthorize("hasAnyRole('ADMIN', 'ALMACEN')")
    @Operation(summary = "Listar todos los Vales de Salida emitidos con su detalle de lotes")
    public ResponseEntity<List<DespachoResponseDTO>> listarDespachos() {
        return ResponseEntity.ok(despachoService.listarDespachos());
    }

    @PostMapping("/despachos")
    @PreAuthorize("hasAnyRole('ADMIN', 'ALMACEN')")
    @Operation(summary = "Registrar nuevo Despacho a Orden de Trabajo descontando stock de lotes LIBERADOS")
    public ResponseEntity<DespachoResponseDTO> crearDespacho(
            @Valid @RequestBody DespachoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(despachoService.crearDespacho(request));
    }
}
