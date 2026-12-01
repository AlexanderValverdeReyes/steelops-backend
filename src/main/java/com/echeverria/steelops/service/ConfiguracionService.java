package com.echeverria.steelops.service;

import com.echeverria.steelops.dto.request.ConfiguracionUpdateRequestDTO;
import com.echeverria.steelops.dto.response.ConfiguracionResponseDTO;

public interface ConfiguracionService {
    ConfiguracionResponseDTO obtenerConfiguracion();
    ConfiguracionResponseDTO actualizarConfiguracion(ConfiguracionUpdateRequestDTO request, String usuarioActual);
}
