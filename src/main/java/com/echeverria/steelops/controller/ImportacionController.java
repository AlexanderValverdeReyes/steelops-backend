package com.echeverria.steelops.controller;

import com.echeverria.steelops.dto.request.ImportacionRequestDTO;
import com.echeverria.steelops.dto.response.ExpedienteImportacionResponseDTO;
import com.echeverria.steelops.dto.response.ImportacionResponseDTO;
import com.echeverria.steelops.service.ImportacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/importaciones")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'LOGISTICA')")
@Tag(name = "2. Módulo Importaciones", description = "Gestión de embarques marítimos, avance Kanban y expediente documental DUA/BL")
public class ImportacionController {

    private final ImportacionService importacionService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LOGISTICA')")
    @Operation(summary = "Listar todas las importaciones registradas")
    public ResponseEntity<List<ImportacionResponseDTO>> listarTodas() {
        return ResponseEntity.ok(importacionService.listarTodas());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LOGISTICA')")
    @Operation(summary = "Registrar nueva importación en estado TRANSITO_MARITIMO")
    public ResponseEntity<ImportacionResponseDTO> crearImportacion(
            @Valid @RequestBody ImportacionRequestDTO request,
            Authentication authentication) {
        String usuario = authentication != null ? authentication.getName() : "logistica";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(importacionService.crearImportacion(request, usuario));
    }

    @PatchMapping("/{id}/avanzar")
    @PreAuthorize("hasAnyRole('ADMIN', 'LOGISTICA')")
    @Operation(summary = "Avanzar etapa aduanera en secuencia Kanban (genera lote en CUARENTENA al pasar a DESCARGA_PATIO)")
    public ResponseEntity<ImportacionResponseDTO> avanzarEstado(
            @PathVariable Long id,
            Authentication authentication) {
        String usuario = authentication != null ? authentication.getName() : "logistica";
        return ResponseEntity.ok(importacionService.avanzarEstado(id, usuario));
    }

    @GetMapping("/{id}/expediente")
    @PreAuthorize("hasAnyRole('ADMIN', 'LOGISTICA')")
    @Operation(summary = "Consultar expediente documental DUA, BL, Packing List y Factura CIF")
    public ResponseEntity<ExpedienteImportacionResponseDTO> obtenerExpediente(@PathVariable Long id) {
        return ResponseEntity.ok(importacionService.obtenerExpediente(id));
    }
}
