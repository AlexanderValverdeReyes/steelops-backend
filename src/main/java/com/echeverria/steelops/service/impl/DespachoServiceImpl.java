package com.echeverria.steelops.service.impl;

import com.echeverria.steelops.dto.request.DespachoRequestDTO;
import com.echeverria.steelops.dto.request.ItemDespachoRequestDTO;
import com.echeverria.steelops.dto.response.DespachoResponseDTO;
import com.echeverria.steelops.dto.response.DetalleDespachoResponseDTO;
import com.echeverria.steelops.dto.response.OrdenTrabajoResponseDTO;
import com.echeverria.steelops.exception.BusinessRuleException;
import com.echeverria.steelops.exception.ResourceNotFoundException;
import com.echeverria.steelops.model.*;
import com.echeverria.steelops.model.enums.EstadoQa;
import com.echeverria.steelops.repository.AuditoriaLogRepository;
import com.echeverria.steelops.repository.DespachoRepository;
import com.echeverria.steelops.repository.LoteInventarioRepository;
import com.echeverria.steelops.repository.OrdenTrabajoRepository;
import com.echeverria.steelops.service.DespachoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@SuppressWarnings("null")
public class DespachoServiceImpl implements DespachoService {

    private final DespachoRepository despachoRepository;
    private final OrdenTrabajoRepository ordenTrabajoRepository;
    private final LoteInventarioRepository loteInventarioRepository;
    private final AuditoriaLogRepository auditoriaLogRepository;

    @Override
    @Transactional(readOnly = true)
    public List<OrdenTrabajoResponseDTO> listarOrdenesTrabajo() {
        return ordenTrabajoRepository.findAll()
                .stream()
                .map(ot -> OrdenTrabajoResponseDTO.builder()
                        .id(ot.getId())
                        .codigoOt(ot.getCodigoOt())
                        .nombreProyecto(ot.getNombreProyecto())
                        .cliente(ot.getCliente())
                        .estado(ot.getEstado())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DespachoResponseDTO> listarDespachos() {
        return despachoRepository.findAllByOrderByFechaDespachoDesc()
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DespachoResponseDTO crearDespacho(DespachoRequestDTO request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new BusinessRuleException("El despacho debe contener al menos un ítem de lote a retirar.");
        }

        OrdenTrabajo ordenTrabajo = ordenTrabajoRepository.findById(request.getOrdenTrabajoId())
                .orElseThrow(() -> new ResourceNotFoundException("Orden de Trabajo no encontrada con ID: " + request.getOrdenTrabajoId()));

        long correlativoVale = despachoRepository.count() + 1;
        String codigoVale = String.format("VAL-2026-%03d", correlativoVale);

        Despacho despacho = Despacho.builder()
                .codigoVale(codigoVale)
                .ordenTrabajo(ordenTrabajo)
                .supervisorResponsable(request.getSupervisorResponsable())
                .observaciones(request.getObservaciones())
                .pesoTotalKg(0.0)
                .fechaDespacho(LocalDateTime.now())
                .detalles(new ArrayList<>())
                .build();

        double pesoTotalAcumuladoKg = 0.0;

        for (ItemDespachoRequestDTO item : request.getItems()) {
            LoteInventario lote = loteInventarioRepository.findById(item.getLoteId())
                    .orElseThrow(() -> new ResourceNotFoundException("Lote de inventario no encontrado con ID: " + item.getLoteId()));

            if (lote.getEstadoQa() != EstadoQa.LIBERADO) {
                throw new BusinessRuleException("Despacho rechazado: El lote " + lote.getCodigoLote()
                        + " está en estado " + lote.getEstadoQa()
                        + ". Solo se pueden despachar lotes LIBERADOS.");
            }

            double longitudDisponible = lote.getLongitudDisponibleM() != null ? lote.getLongitudDisponibleM() : 0.0;
            double pesoDisponible = lote.getPesoDisponibleKg() != null ? lote.getPesoDisponibleKg() : 0.0;

            if (item.getLongitudRetiradaM() == null || item.getLongitudRetiradaM() <= 0) {
                throw new BusinessRuleException("La longitud a retirar del lote " + lote.getCodigoLote() + " debe ser mayor a 0.");
            }

            if (item.getLongitudRetiradaM() > longitudDisponible || longitudDisponible <= 0) {
                throw new BusinessRuleException(String.format(
                        "Stock insuficiente en el lote %s: longitud solicitada %.2f m supera la longitud disponible %.2f m.",
                        lote.getCodigoLote(), item.getLongitudRetiradaM(), longitudDisponible));
            }

            double pesoRetiradoKg;
            if (item.getPesoRetiradoKg() != null && item.getPesoRetiradoKg() > 0) {
                if (item.getPesoRetiradoKg() > pesoDisponible) {
                    throw new BusinessRuleException(String.format(
                            "Stock insuficiente en el lote %s: peso solicitado %.2f kg supera el peso disponible %.2f kg.",
                            lote.getCodigoLote(), item.getPesoRetiradoKg(), pesoDisponible));
                }
                pesoRetiradoKg = Math.round(item.getPesoRetiradoKg() * 100.0) / 100.0;
            } else {
                double proporcion = item.getLongitudRetiradaM() / longitudDisponible;
                pesoRetiradoKg = Math.round((pesoDisponible * proporcion) * 100.0) / 100.0;
            }

            double nuevaLongitud = Math.max(0.0, Math.round((longitudDisponible - item.getLongitudRetiradaM()) * 100.0) / 100.0);
            double nuevoPeso = Math.max(0.0, Math.round((pesoDisponible - pesoRetiradoKg) * 100.0) / 100.0);

            lote.setLongitudDisponibleM(nuevaLongitud);
            lote.setPesoDisponibleKg(nuevoPeso);
            lote.setOtAsignada(ordenTrabajo);
            loteInventarioRepository.save(lote);

            DetalleDespacho detalle = DetalleDespacho.builder()
                    .despacho(despacho)
                    .lote(lote)
                    .longitudRetiradaM(item.getLongitudRetiradaM())
                    .pesoRetiradoKg(pesoRetiradoKg)
                    .build();

            despacho.getDetalles().add(detalle);
            pesoTotalAcumuladoKg += pesoRetiradoKg;
        }

        despacho.setPesoTotalKg(Math.round(pesoTotalAcumuladoKg * 100.0) / 100.0);
        Despacho guardado = despachoRepository.save(despacho);

        auditoriaLogRepository.save(AuditoriaLog.builder()
                .usuario(request.getSupervisorResponsable())
                .modulo("DESPACHOS")
                .accion("EMISION_VALE_SALIDA")
                .detalle(String.format("Vale %s emitido hacia %s (%s) por %.2f kg (%d lotes).",
                        guardado.getCodigoVale(), ordenTrabajo.getCodigoOt(), ordenTrabajo.getNombreProyecto(),
                        guardado.getPesoTotalKg(), guardado.getDetalles().size()))
                .fechaHora(LocalDateTime.now())
                .build());

        return toResponseDTO(guardado);
    }

    private DespachoResponseDTO toResponseDTO(Despacho d) {
        List<DetalleDespachoResponseDTO> detallesDto = d.getDetalles() != null
                ? d.getDetalles().stream()
                .map(det -> DetalleDespachoResponseDTO.builder()
                        .id(det.getId())
                        .loteId(det.getLote() != null ? det.getLote().getId() : null)
                        .codigoLote(det.getLote() != null ? det.getLote().getCodigoLote() : null)
                        .tipoPerfil(det.getLote() != null ? det.getLote().getTipoPerfil() : null)
                        .normaAstm(det.getLote() != null ? det.getLote().getNormaAstm() : null)
                        .coladaHeatNumber(det.getLote() != null ? det.getLote().getColadaHeatNumber() : null)
                        .longitudRetiradaM(det.getLongitudRetiradaM())
                        .pesoRetiradoKg(det.getPesoRetiradoKg())
                        .build())
                .collect(Collectors.toList())
                : List.of();

        return DespachoResponseDTO.builder()
                .id(d.getId())
                .codigoVale(d.getCodigoVale())
                .ordenTrabajoId(d.getOrdenTrabajo() != null ? d.getOrdenTrabajo().getId() : null)
                .codigoOt(d.getOrdenTrabajo() != null ? d.getOrdenTrabajo().getCodigoOt() : null)
                .nombreProyecto(d.getOrdenTrabajo() != null ? d.getOrdenTrabajo().getNombreProyecto() : null)
                .cliente(d.getOrdenTrabajo() != null ? d.getOrdenTrabajo().getCliente() : null)
                .supervisorResponsable(d.getSupervisorResponsable())
                .pesoTotalKg(d.getPesoTotalKg())
                .observaciones(d.getObservaciones())
                .fechaDespacho(d.getFechaDespacho())
                .detalles(detallesDto)
                .build();
    }
}
