package com.echeverria.steelops.service;

import com.echeverria.steelops.dto.response.LoteInventarioResponseDTO;
import com.echeverria.steelops.model.enums.EstadoQa;

import java.util.List;

public interface InventarioService {
    List<LoteInventarioResponseDTO> listarInventario(String search, String ubicacion, EstadoQa estadoQa);
    byte[] exportarInventarioCsv();
}
