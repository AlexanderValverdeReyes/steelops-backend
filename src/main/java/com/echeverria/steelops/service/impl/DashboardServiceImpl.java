package com.echeverria.steelops.service.impl;

import com.echeverria.steelops.dto.response.AuditoriaLogResponseDTO;
import com.echeverria.steelops.dto.response.DashboardResumenResponseDTO;
import com.echeverria.steelops.dto.response.ImportacionResponseDTO;
import com.echeverria.steelops.model.Importacion;
import com.echeverria.steelops.model.LoteInventario;
import com.echeverria.steelops.model.ParametroSistema;
import com.echeverria.steelops.model.enums.EstadoAduanero;
import com.echeverria.steelops.model.enums.EstadoQa;
import com.echeverria.steelops.repository.*;
import com.echeverria.steelops.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@SuppressWarnings("null")
public class DashboardServiceImpl implements DashboardService {

    private final ImportacionRepository importacionRepository;
    private final LoteInventarioRepository loteInventarioRepository;
    private final RetazoUtilRepository retazoUtilRepository;
    private final ParametroSistemaRepository parametroSistemaRepository;
    private final AuditoriaLogRepository auditoriaLogRepository;

    @Override
    @Transactional(readOnly = true)
    public DashboardResumenResponseDTO obtenerResumenDashboard() {
        int umbralAduana = obtenerUmbralAduana();

        Double tonelajeTransito = Optional.ofNullable(
                importacionRepository.sumToneladasByEstado(EstadoAduanero.TRANSITO_MARITIMO)).orElse(0.0);
        Double tonelajeAduanaRiesgo = Optional.ofNullable(
                importacionRepository.sumToneladasEnRiesgoAduana(umbralAduana)).orElse(0.0);
        Double stockLiberadoKg = Optional.ofNullable(
                loteInventarioRepository.sumStockLiberadoKg()).orElse(0.0);
        Double metrosRetazosUtiles = Optional.ofNullable(
                retazoUtilRepository.sumMetrosRetazosDisponibles()).orElse(0.0);

        // Alertas Reactivas: Embarques con diasEnPuerto > umbralAduana y Lotes en CUARENTENA
        List<String> alertasReactivas = new ArrayList<>();
        List<Importacion> importacionesRiesgo = importacionRepository.findAlertasAduanaSuperanUmbral(umbralAduana);
        for (Importacion imp : importacionesRiesgo) {
            alertasReactivas.add(String.format(
                    "ALERTA ADUANA: Embarque %s (%s - %.1f T) acumula %d días en Puerto del Callao (Umbral máx: %d días).",
                    imp.getCodigoImp(), imp.getProveedor(), imp.getToneladas(), imp.getDiasEnPuerto(), umbralAduana
            ));
        }

        List<LoteInventario> lotesCuarentena = loteInventarioRepository.findByEstadoQa(EstadoQa.CUARENTENA);
        for (LoteInventario lote : lotesCuarentena) {
            alertasReactivas.add(String.format(
                    "PENDIENTE QA/QC: Lote %s (%s, Colada %s) en CUARENTENA en %s sin validación MTR.",
                    lote.getCodigoLote(), lote.getTipoPerfil(), lote.getColadaHeatNumber(), lote.getUbicacionPatio()
            ));
        }

        // Mini-Kanban de Importaciones por estado
        Map<String, Object> miniKanban = new LinkedHashMap<>();
        for (EstadoAduanero estado : EstadoAduanero.values()) {
            List<ImportacionResponseDTO> listaEstado = importacionRepository.findByEstadoAduanero(estado)
                    .stream()
                    .map(imp -> ImportacionResponseDTO.builder()
                            .id(imp.getId())
                            .codigoImp(imp.getCodigoImp())
                            .proveedor(imp.getProveedor())
                            .paisOrigen(imp.getPaisOrigen())
                            .tipoMaterial(imp.getTipoMaterial())
                            .normaAstm(imp.getNormaAstm())
                            .toneladas(imp.getToneladas())
                            .estadoAduanero(imp.getEstadoAduanero())
                            .diasEnPuerto(imp.getDiasEnPuerto())
                            .dua(imp.getDua())
                            .bl(imp.getBl())
                            .incoterm(imp.getIncoterm())
                            .fechaRegistro(imp.getFechaRegistro())
                            .enRiesgoDemora(imp.getEstadoAduanero() == EstadoAduanero.ADUANA_AGENTE && imp.getDiasEnPuerto() > umbralAduana)
                            .build())
                    .collect(Collectors.toList());

            Map<String, Object> infoColumna = new LinkedHashMap<>();
            infoColumna.put("cantidad", listaEstado.size());
            infoColumna.put("toneladasTotales", listaEstado.stream().mapToDouble(ImportacionResponseDTO::getToneladas).sum());
            infoColumna.put("embarques", listaEstado);
            miniKanban.put(estado.name(), infoColumna);
        }

        // Top 5 últimos movimientos de Auditoría
        List<AuditoriaLogResponseDTO> ultimosMovimientos = auditoriaLogRepository.findTop5ByOrderByFechaHoraDesc()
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

        return DashboardResumenResponseDTO.builder()
                .tonelajeTransito(tonelajeTransito)
                .tonelajeAduanaRiesgo(tonelajeAduanaRiesgo)
                .stockLiberadoKg(stockLiberadoKg)
                .metrosRetazosUtiles(metrosRetazosUtiles)
                .alertasReactivas(alertasReactivas)
                .miniKanban(miniKanban)
                .ultimosMovimientos(ultimosMovimientos)
                .build();
    }

    private int obtenerUmbralAduana() {
        return parametroSistemaRepository.findById("dias_alerta_aduana")
                .map(ParametroSistema::getValor)
                .map(val -> {
                    try {
                        return Integer.parseInt(val.trim());
                    } catch (NumberFormatException e) {
                        return 3;
                    }
                })
                .orElse(3);
    }
}
