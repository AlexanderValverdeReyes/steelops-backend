package com.echeverria.steelops.service.impl;

import com.echeverria.steelops.dto.response.AuditoriaLogResponseDTO;
import com.echeverria.steelops.dto.response.ReporteMetricasResponseDTO;
import com.echeverria.steelops.model.enums.EstadoAduanero;
import com.echeverria.steelops.model.enums.EstadoQa;
import com.echeverria.steelops.repository.*;
import com.echeverria.steelops.service.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReporteServiceImpl implements ReporteService {

    private final LoteInventarioRepository loteInventarioRepository;
    private final RegistroCorteRepository registroCorteRepository;
    private final RetazoUtilRepository retazoUtilRepository;
    private final ImportacionRepository importacionRepository;
    private final DespachoRepository despachoRepository;
    private final AuditoriaLogRepository auditoriaLogRepository;

    @Override
    @Transactional(readOnly = true)
    public ReporteMetricasResponseDTO obtenerMetricas() {
        Double pesoDespachadoKg = Optional.ofNullable(despachoRepository.sumPesoTotalDespachadoKg()).orElse(0.0);
        Double pesoConsumidoKg = Optional.ofNullable(loteInventarioRepository.sumPesoConsumidoKg()).orElse(0.0);
        Double kgScrap = Optional.ofNullable(registroCorteRepository.sumScrapAcumuladoKg()).orElse(0.0);
        Double kgRetazosUtiles = Optional.ofNullable(retazoUtilRepository.sumPesoTotalRetazosKg()).orElse(0.0);

        double baseProcesada = Math.max(pesoConsumidoKg, pesoDespachadoKg + kgScrap + kgRetazosUtiles);
        double kgAprovechados = Math.max(0.0, Math.round((baseProcesada - kgScrap) * 100.0) / 100.0);

        double porcentajeEficiencia = (kgAprovechados + kgScrap) > 0
                ? Math.round((kgAprovechados / (kgAprovechados + kgScrap)) * 10000.0) / 100.0
                : 100.0;

        Double diasPromedioAduana = Optional.ofNullable(importacionRepository.avgDiasEnPuerto())
                .map(val -> Math.round(val * 100.0) / 100.0)
                .orElse(0.0);

        Map<String, Long> totalLotesPorEstado = new LinkedHashMap<>();
        for (EstadoQa estadoQa : EstadoQa.values()) {
            Long count = Optional.ofNullable(loteInventarioRepository.countByEstadoQa(estadoQa)).orElse(0L);
            totalLotesPorEstado.put(estadoQa.name(), count);
        }

        Map<String, Double> toneladasPorEstadoAduanero = new LinkedHashMap<>();
        for (EstadoAduanero estadoAduanero : EstadoAduanero.values()) {
            Double sumTon = Optional.ofNullable(importacionRepository.sumToneladasByEstado(estadoAduanero)).orElse(0.0);
            toneladasPorEstadoAduanero.put(estadoAduanero.name(), sumTon);
        }

        return ReporteMetricasResponseDTO.builder()
                .kgAprovechados(kgAprovechados)
                .kgScrap(kgScrap)
                .kgRetazosUtiles(kgRetazosUtiles)
                .porcentajeEficiencia(porcentajeEficiencia)
                .diasPromedioAduana(diasPromedioAduana)
                .totalLotesPorEstado(totalLotesPorEstado)
                .toneladasPorEstadoAduanero(toneladasPorEstadoAduanero)
                .totalDespachosEmitidos(despachoRepository.count())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditoriaLogResponseDTO> listarAuditoria() {
        return auditoriaLogRepository.findAllByOrderByFechaHoraDesc()
                .stream()
                .map(log -> AuditoriaLogResponseDTO.builder()
                        .id(log.getId())
                        .usuario(log.getUsuario())
                        .modulo(log.getModulo())
                        .accion(log.getAccion())
                        .detalle(log.getDetalle())
                        .fechaHora(log.getFechaHora())
                        .build())
                .collect(Collectors.toList());
    }
}
