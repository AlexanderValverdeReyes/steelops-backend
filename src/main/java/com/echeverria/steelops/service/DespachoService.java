package com.echeverria.steelops.service;

import com.echeverria.steelops.dto.request.DespachoRequestDTO;
import com.echeverria.steelops.dto.response.DespachoResponseDTO;
import com.echeverria.steelops.dto.response.OrdenTrabajoResponseDTO;

import java.util.List;

public interface DespachoService {
    List<OrdenTrabajoResponseDTO> listarOrdenesTrabajo();
    List<DespachoResponseDTO> listarDespachos();
    DespachoResponseDTO crearDespacho(DespachoRequestDTO request);
}
