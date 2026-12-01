package com.echeverria.steelops.controller;

import com.echeverria.steelops.dto.request.EjecutarCorteRequestDTO;
import com.echeverria.steelops.dto.request.ReasignarRetazoRequestDTO;
import com.echeverria.steelops.dto.response.RegistroCorteResponseDTO;
import com.echeverria.steelops.dto.response.RetazoUtilResponseDTO;
import com.echeverria.steelops.dto.response.ScrapAcumuladoResponseDTO;
import com.echeverria.steelops.service.CorteService;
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
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'ALMACEN')")
@Tag(name = "5. Módulo Retazos y Excedentes", description = "Simulador de corte, bifurcación Retazo Útil vs Scrap y reasignación a OTs")
public class CorteRetazoController {

    private final CorteService corteService;

    @PostMapping("/cortes/ejecutar")
    @PreAuthorize("hasAnyRole('ADMIN', 'ALMACEN')")
    @Operation(summary = "Ejecutar corte de perfil liberado y clasificar sobrante como Retazo Útil (> umbral) o Scrap (<= umbral)")
    public ResponseEntity<RegistroCorteResponseDTO> ejecutarCorte(
            @Valid @RequestBody EjecutarCorteRequestDTO request,
            Authentication authentication) {
        if ((request.getEjecutadoPor() == null || request.getEjecutadoPor().isBlank()) && authentication != null) {
            request.setEjecutadoPor(authentication.getName());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(corteService.ejecutarCorte(request));
    }

    @GetMapping("/cortes/scrap-acumulado")
    @PreAuthorize("hasAnyRole('ADMIN', 'ALMACEN')")
    @Operation(summary = "Consultar total de Scrap acumulado en kg e historial de cortes")
    public ResponseEntity<ScrapAcumuladoResponseDTO> obtenerScrapAcumulado() {
        return ResponseEntity.ok(corteService.obtenerScrapAcumulado());
    }

    @GetMapping("/retazos")
    @PreAuthorize("hasAnyRole('ADMIN', 'ALMACEN')")
    @Operation(summary = "Listar todos los retazos útiles generados con trazabilidad de colada")
    public ResponseEntity<List<RetazoUtilResponseDTO>> listarRetazos() {
        return ResponseEntity.ok(corteService.listarRetazos());
    }

    @PatchMapping("/retazos/{id}/reasignar")
    @PreAuthorize("hasAnyRole('ADMIN', 'ALMACEN')")
    @Operation(summary = "Asignar o reasignar un retazo útil a una Orden de Trabajo")
    public ResponseEntity<RetazoUtilResponseDTO> reasignarRetazo(
            @PathVariable Long id,
            @Valid @RequestBody ReasignarRetazoRequestDTO request,
            Authentication authentication) {
        if ((request.getUsuarioResponsable() == null || request.getUsuarioResponsable().isBlank()) && authentication != null) {
            request.setUsuarioResponsable(authentication.getName());
        }
        return ResponseEntity.ok(corteService.reasignarRetazo(id, request));
    }
}
