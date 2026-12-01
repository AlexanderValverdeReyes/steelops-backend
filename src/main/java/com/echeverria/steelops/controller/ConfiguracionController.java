package com.echeverria.steelops.controller;

import com.echeverria.steelops.dto.request.ConfiguracionUpdateRequestDTO;
import com.echeverria.steelops.dto.response.ConfiguracionResponseDTO;
import com.echeverria.steelops.service.ConfiguracionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/configuracion")
@RequiredArgsConstructor
@Tag(name = "8. Módulo Configuración del Sistema", description = "Gestión dinámica de umbrales operativos y datos corporativos")
public class ConfiguracionController {

    private final ConfiguracionService configuracionService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Obtener parámetros globales de configuración de SteelOps WMS")
    public ResponseEntity<ConfiguracionResponseDTO> obtenerConfiguracion() {
        return ResponseEntity.ok(configuracionService.obtenerConfiguracion());
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar parámetros dinámicos (dias_alerta_aduana, longitud_min_retazo, almacen_activo, empresa_nombre)")
    public ResponseEntity<ConfiguracionResponseDTO> actualizarConfiguracion(
            @Valid @RequestBody ConfiguracionUpdateRequestDTO request,
            Authentication authentication) {
        String usuario = authentication != null ? authentication.getName() : "admin";
        return ResponseEntity.ok(configuracionService.actualizarConfiguracion(request, usuario));
    }
}
