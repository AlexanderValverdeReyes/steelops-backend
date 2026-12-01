package com.echeverria.steelops.service;

import com.echeverria.steelops.dto.request.RechazarRncRequestDTO;
import com.echeverria.steelops.dto.request.ValidarMtrRequestDTO;
import com.echeverria.steelops.dto.response.InspeccionQaQcResponseDTO;
import com.echeverria.steelops.model.enums.EstadoQa;

import java.util.List;

public interface QaQcService {
    List<InspeccionQaQcResponseDTO> listarLotesQaQc(EstadoQa estado);
    InspeccionQaQcResponseDTO validarMtr(Long loteId, ValidarMtrRequestDTO request);
    InspeccionQaQcResponseDTO rechazarRnc(Long loteId, RechazarRncRequestDTO request);
}
