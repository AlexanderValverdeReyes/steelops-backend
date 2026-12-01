package com.echeverria.steelops.service;

import com.echeverria.steelops.dto.request.EjecutarCorteRequestDTO;
import com.echeverria.steelops.dto.request.ReasignarRetazoRequestDTO;
import com.echeverria.steelops.dto.response.RegistroCorteResponseDTO;
import com.echeverria.steelops.dto.response.RetazoUtilResponseDTO;
import com.echeverria.steelops.dto.response.ScrapAcumuladoResponseDTO;

import java.util.List;

public interface CorteService {
    RegistroCorteResponseDTO ejecutarCorte(EjecutarCorteRequestDTO request);
    ScrapAcumuladoResponseDTO obtenerScrapAcumulado();
    List<RetazoUtilResponseDTO> listarRetazos();
    RetazoUtilResponseDTO reasignarRetazo(Long retazoId, ReasignarRetazoRequestDTO request);
}
