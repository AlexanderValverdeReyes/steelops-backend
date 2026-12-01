package com.echeverria.steelops.controller;

import com.echeverria.steelops.dto.request.RechazarRncRequestDTO;
import com.echeverria.steelops.dto.request.ValidarMtrRequestDTO;
import com.echeverria.steelops.dto.response.InspeccionQaQcResponseDTO;
import com.echeverria.steelops.model.enums.EstadoQa;
import com.echeverria.steelops.service.QaQcService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/qa-qc")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'QA_QC')")
@Tag(name = "3. Módulo Recepción QA/QC", description = "Validación de Certificados MTR (Mill Test Report) y Reportes de No Conformidad (RNC)")
public class QaQcController {

    private final QaQcService qaQcService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'QA_QC')")
    @Operation(summary = "Listar lotes e inspecciones QA/QC con filtro opcional por estado (CUARENTENA, LIBERADO, RECHAZADO)")
    public ResponseEntity<List<InspeccionQaQcResponseDTO>> listarInspecciones(
            @RequestParam(required = false) EstadoQa estado) {
        return ResponseEntity.ok(qaQcService.listarLotesQaQc(estado));
    }

    @PostMapping("/{loteId}/validar-mtr")
    @PreAuthorize("hasAnyRole('ADMIN', 'QA_QC')")
    @Operation(summary = "Validar Certificado MTR de colada y liberar lote para producción")
    public ResponseEntity<InspeccionQaQcResponseDTO> validarMtr(
            @PathVariable Long loteId,
            @Valid @RequestBody ValidarMtrRequestDTO request) {
        return ResponseEntity.ok(qaQcService.validarMtr(loteId, request));
    }

    @PostMapping("/{loteId}/rechazar-rnc")
    @PreAuthorize("hasAnyRole('ADMIN', 'QA_QC')")
    @Operation(summary = "Emitir Reporte de No Conformidad (RNC) y bloquear lote como RECHAZADO")
    public ResponseEntity<InspeccionQaQcResponseDTO> rechazarRnc(
            @PathVariable Long loteId,
            @Valid @RequestBody RechazarRncRequestDTO request) {
        return ResponseEntity.ok(qaQcService.rechazarRnc(loteId, request));
    }
}
