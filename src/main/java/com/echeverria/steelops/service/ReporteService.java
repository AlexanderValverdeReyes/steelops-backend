package com.echeverria.steelops.service;

import com.echeverria.steelops.dto.response.AuditoriaLogResponseDTO;
import com.echeverria.steelops.dto.response.ReporteMetricasResponseDTO;

import java.util.List;

public interface ReporteService {
    ReporteMetricasResponseDTO obtenerMetricas();
    List<AuditoriaLogResponseDTO> listarAuditoria();
}
