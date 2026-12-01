package com.echeverria.steelops.service.impl;

import com.echeverria.steelops.dto.request.RechazarRncRequestDTO;
import com.echeverria.steelops.dto.request.ValidarMtrRequestDTO;
import com.echeverria.steelops.dto.response.InspeccionQaQcResponseDTO;
import com.echeverria.steelops.exception.BusinessRuleException;
import com.echeverria.steelops.exception.ResourceNotFoundException;
import com.echeverria.steelops.model.AuditoriaLog;
import com.echeverria.steelops.model.InspeccionQaQc;
import com.echeverria.steelops.model.LoteInventario;
import com.echeverria.steelops.model.enums.EstadoQa;
import com.echeverria.steelops.repository.AuditoriaLogRepository;
import com.echeverria.steelops.repository.InspeccionQaQcRepository;
import com.echeverria.steelops.repository.LoteInventarioRepository;
import com.echeverria.steelops.service.QaQcService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@SuppressWarnings("null")
public class QaQcServiceImpl implements QaQcService {

    private final LoteInventarioRepository loteInventarioRepository;
    private final InspeccionQaQcRepository inspeccionQaQcRepository;
    private final AuditoriaLogRepository auditoriaLogRepository;

    @Override
    @Transactional(readOnly = true)
    public List<InspeccionQaQcResponseDTO> listarLotesQaQc(EstadoQa estado) {
        List<LoteInventario> lotes = (estado != null)
                ? loteInventarioRepository.findByEstadoQa(estado)
                : loteInventarioRepository.findAll();

        return lotes.stream()
                .map(lote -> {
                    Optional<InspeccionQaQc> inspOpt = inspeccionQaQcRepository.findByLoteId(lote.getId());
                    return toResponseDTO(lote, inspOpt.orElse(null));
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InspeccionQaQcResponseDTO validarMtr(Long loteId, ValidarMtrRequestDTO request) {
        Objects.requireNonNull(loteId, "El ID no puede ser nulo");
        LoteInventario lote = loteInventarioRepository.findById(loteId)
                .orElseThrow(() -> new ResourceNotFoundException("Lote de inventario no encontrado con ID: " + loteId));

        lote.setEstadoQa(EstadoQa.LIBERADO);
        lote.setMtrAdjunto(true);
        LoteInventario loteActualizado = loteInventarioRepository.save(lote);

        InspeccionQaQc inspeccion = inspeccionQaQcRepository.findByLoteId(loteId)
                .orElseGet(InspeccionQaQc::new);

        inspeccion.setLote(loteActualizado);
        inspeccion.setInspectorResponsable(request.getInspectorResponsable());
        inspeccion.setResultado("APROBADO");
        inspeccion.setCarbonoPct(request.getCarbonoPct());
        inspeccion.setManganesoPct(request.getManganesoPct());
        inspeccion.setLimiteFluenciaMpa(request.getLimiteFluenciaMpa());
        inspeccion.setObservacionesRnc(request.getObservaciones() != null
                ? request.getObservaciones()
                : "Certificado MTR conforme a norma " + loteActualizado.getNormaAstm());
        inspeccion.setFechaInspeccion(LocalDateTime.now());

        InspeccionQaQc guardada = inspeccionQaQcRepository.save(inspeccion);

        auditoriaLogRepository.save(AuditoriaLog.builder()
                .usuario(request.getInspectorResponsable())
                .modulo("QA/QC")
                .accion("VALIDACION_MTR_LIBERADO")
                .detalle(String.format("Lote %s (Colada %s) LIBERADO tras validación MTR (%%C=%.2f, %%Mn=%.2f, Fluencia=%.0f MPa).",
                        loteActualizado.getCodigoLote(), loteActualizado.getColadaHeatNumber(),
                        request.getCarbonoPct(), request.getManganesoPct(), request.getLimiteFluenciaMpa()))
                .fechaHora(LocalDateTime.now())
                .build());

        return toResponseDTO(loteActualizado, guardada);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InspeccionQaQcResponseDTO rechazarRnc(Long loteId, RechazarRncRequestDTO request) {
        if (request.getObservacionesRnc() == null || request.getObservacionesRnc().trim().isEmpty()) {
            throw new BusinessRuleException("El motivo del Reporte de No Conformidad (RNC) es estrictamente obligatorio.");
        }

        Objects.requireNonNull(loteId, "El ID no puede ser nulo");
        LoteInventario lote = loteInventarioRepository.findById(loteId)
                .orElseThrow(() -> new ResourceNotFoundException("Lote de inventario no encontrado con ID: " + loteId));

        lote.setEstadoQa(EstadoQa.RECHAZADO);
        lote.setMtrAdjunto(false);
        LoteInventario loteActualizado = loteInventarioRepository.save(lote);

        InspeccionQaQc inspeccion = inspeccionQaQcRepository.findByLoteId(loteId)
                .orElseGet(InspeccionQaQc::new);

        inspeccion.setLote(loteActualizado);
        inspeccion.setInspectorResponsable(request.getInspectorResponsable());
        inspeccion.setResultado("RECHAZADO");
        inspeccion.setCarbonoPct(request.getCarbonoPct());
        inspeccion.setManganesoPct(request.getManganesoPct());
        inspeccion.setLimiteFluenciaMpa(request.getLimiteFluenciaMpa());
        inspeccion.setObservacionesRnc(request.getObservacionesRnc().trim());
        inspeccion.setFechaInspeccion(LocalDateTime.now());

        InspeccionQaQc guardada = inspeccionQaQcRepository.save(inspeccion);

        auditoriaLogRepository.save(AuditoriaLog.builder()
                .usuario(request.getInspectorResponsable())
                .modulo("QA/QC")
                .accion("RECHAZO_RNC")
                .detalle(String.format("Lote %s (Colada %s) RECHAZADO por RNC. Motivo: %s",
                        loteActualizado.getCodigoLote(), loteActualizado.getColadaHeatNumber(), request.getObservacionesRnc()))
                .fechaHora(LocalDateTime.now())
                .build());

        return toResponseDTO(loteActualizado, guardada);
    }

    private InspeccionQaQcResponseDTO toResponseDTO(LoteInventario lote, InspeccionQaQc insp) {
        return InspeccionQaQcResponseDTO.builder()
                .id(insp != null ? insp.getId() : null)
                .loteId(lote.getId())
                .codigoLote(lote.getCodigoLote())
                .tipoPerfil(lote.getTipoPerfil())
                .normaAstm(lote.getNormaAstm())
                .coladaHeatNumber(lote.getColadaHeatNumber())
                .longitudDisponibleM(lote.getLongitudDisponibleM())
                .pesoDisponibleKg(lote.getPesoDisponibleKg())
                .ubicacionPatio(lote.getUbicacionPatio())
                .estadoQa(lote.getEstadoQa())
                .mtrAdjunto(lote.getMtrAdjunto())
                .inspectorResponsable(insp != null ? insp.getInspectorResponsable() : "Pendiente Inspección")
                .resultado(insp != null ? insp.getResultado() : "EN_CUARENTENA")
                .carbonoPct(insp != null ? insp.getCarbonoPct() : null)
                .manganesoPct(insp != null ? insp.getManganesoPct() : null)
                .limiteFluenciaMpa(insp != null ? insp.getLimiteFluenciaMpa() : null)
                .observacionesRnc(insp != null ? insp.getObservacionesRnc() : null)
                .fechaInspeccion(insp != null ? insp.getFechaInspeccion() : null)
                .build();
    }
}
