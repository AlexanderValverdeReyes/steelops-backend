package com.echeverria.steelops.service;

import com.echeverria.steelops.dto.request.ImportacionRequestDTO;
import com.echeverria.steelops.dto.response.ExpedienteImportacionResponseDTO;
import com.echeverria.steelops.dto.response.ImportacionResponseDTO;

import java.util.List;

public interface ImportacionService {
    List<ImportacionResponseDTO> listarTodas();
    ImportacionResponseDTO crearImportacion(ImportacionRequestDTO request, String usuarioActual);
    ImportacionResponseDTO avanzarEstado(Long id, String usuarioActual);
    ExpedienteImportacionResponseDTO obtenerExpediente(Long id);
}
