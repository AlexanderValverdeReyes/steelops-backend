package com.echeverria.steelops.service.impl;

import com.echeverria.steelops.dto.request.EjecutarCorteRequestDTO;
import com.echeverria.steelops.dto.request.ReasignarRetazoRequestDTO;
import com.echeverria.steelops.dto.response.RegistroCorteResponseDTO;
import com.echeverria.steelops.dto.response.RetazoUtilResponseDTO;
import com.echeverria.steelops.dto.response.ScrapAcumuladoResponseDTO;
import com.echeverria.steelops.exception.BusinessRuleException;
import com.echeverria.steelops.exception.ResourceNotFoundException;
import com.echeverria.steelops.model.*;
import com.echeverria.steelops.model.enums.EstadoQa;
import com.echeverria.steelops.model.enums.EstadoRetazo;
import com.echeverria.steelops.model.enums.TipoSobrante;
import com.echeverria.steelops.repository.*;
import com.echeverria.steelops.service.CorteService;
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
public class CorteServiceImpl implements CorteService {

    private final LoteInventarioRepository loteInventarioRepository;
    private final OrdenTrabajoRepository ordenTrabajoRepository;
    private final RetazoUtilRepository retazoUtilRepository;
    private final RegistroCorteRepository registroCorteRepository;
    private final ParametroSistemaRepository parametroSistemaRepository;
    private final AuditoriaLogRepository auditoriaLogRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RegistroCorteResponseDTO ejecutarCorte(EjecutarCorteRequestDTO request) {
        LoteInventario lote = loteInventarioRepository.findById(request.getLoteId())
                .orElseThrow(() -> new ResourceNotFoundException("Lote de inventario no encontrado con ID: " + request.getLoteId()));

        if (lote.getEstadoQa() != EstadoQa.LIBERADO) {
            throw new BusinessRuleException("Operación denegada: El lote " + lote.getCodigoLote()
                    + " se encuentra en estado " + lote.getEstadoQa()
                    + ". Solo se permite cortar lotes en estado LIBERADO con MTR validado.");
        }

        if (request.getLongitudRequeridaM() == null || request.getLongitudRequeridaM() <= 0) {
            throw new BusinessRuleException("La longitud requerida de corte debe ser estrictamente mayor a 0 metros.");
        }

        double longitudDisponibleActual = lote.getLongitudDisponibleM() != null ? lote.getLongitudDisponibleM() : 0.0;
        if (request.getLongitudRequeridaM() > longitudDisponibleActual) {
            throw new BusinessRuleException(String.format(
                    "Longitud insuficiente en el lote %s: requerido %.2f m, disponible %.2f m.",
                    lote.getCodigoLote(), request.getLongitudRequeridaM(), longitudDisponibleActual));
        }

        OrdenTrabajo otDestino = ordenTrabajoRepository.findById(request.getOtDestinoId())
                .orElseThrow(() -> new ResourceNotFoundException("Orden de Trabajo no encontrada con ID: " + request.getOtDestinoId()));

        double pesoDisponibleActual = lote.getPesoDisponibleKg() != null ? lote.getPesoDisponibleKg() : 0.0;
        double pesoPorMetro = longitudDisponibleActual > 0 ? (pesoDisponibleActual / longitudDisponibleActual) : 0.0;

        double sobranteM = Math.round((longitudDisponibleActual - request.getLongitudRequeridaM()) * 100.0) / 100.0;
        double pesoSobranteKg = Math.round((sobranteM * pesoPorMetro) * 100.0) / 100.0;

        double umbralMinRetazo = obtenerUmbralMinRetazo();
        String operador = (request.getEjecutadoPor() != null && !request.getEjecutadoPor().isBlank())
                ? request.getEjecutadoPor()
                : "almacen";

        TipoSobrante tipoSobrante;
        double scrapGeneradoKg;
        RetazoUtil retazoCreado = null;
        String mensajeResultado;

        if (sobranteM > umbralMinRetazo) {
            tipoSobrante = TipoSobrante.RETAZO_UTIL;
            scrapGeneradoKg = 0.0;

            long correlativo = retazoUtilRepository.countByLotePadreId(lote.getId()) + 1;
            String codigoBaseLote = lote.getCodigoLote().replace("-", "");
            String codigoHijo = String.format("RET-%s-%d", codigoBaseLote, correlativo);

            RetazoUtil nuevoRetazo = RetazoUtil.builder()
                    .codigoHijo(codigoHijo)
                    .lotePadre(lote)
                    .coladaOriginal(lote.getColadaHeatNumber())
                    .tipoPerfil(lote.getTipoPerfil())
                    .normaAstm(lote.getNormaAstm())
                    .longitudRemanenteM(sobranteM)
                    .pesoEstimadoKg(pesoSobranteKg)
                    .estado(EstadoRetazo.DISPONIBLE)
                    .otAsignada(null)
                    .fechaGeneracion(LocalDateTime.now())
                    .build();

            retazoCreado = retazoUtilRepository.save(nuevoRetazo);
            mensajeResultado = String.format(
                    "Corte exitoso. Sobrante de %.2f m (> %.2f m) catalogado como RETAZO_UTIL (%s) heredando colada %s.",
                    sobranteM, umbralMinRetazo, retazoCreado.getCodigoHijo(), retazoCreado.getColadaOriginal());
        } else {
            tipoSobrante = TipoSobrante.SCRAP;
            scrapGeneradoKg = pesoSobranteKg;
            mensajeResultado = String.format(
                    "Corte exitoso. Sobrante de %.2f m (<= %.2f m) registrado como SCRAP (%.2f kg de merma).",
                    sobranteM, umbralMinRetazo, scrapGeneradoKg);
        }

        // Actualizar lote padre tras procesar el perfil completo
        lote.setLongitudDisponibleM(0.0);
        lote.setPesoDisponibleKg(0.0);
        lote.setOtAsignada(otDestino);
        loteInventarioRepository.save(lote);

        RegistroCorte registroCorte = RegistroCorte.builder()
                .loteOrigen(lote)
                .otDestino(otDestino)
                .longitudRequeridaM(request.getLongitudRequeridaM())
                .sobranteM(sobranteM)
                .tipoSobrante(tipoSobrante)
                .scrapGeneradoKg(scrapGeneradoKg)
                .ejecutadoPor(operador)
                .fechaCorte(LocalDateTime.now())
                .build();

        RegistroCorte corteGuardado = registroCorteRepository.save(registroCorte);

        auditoriaLogRepository.save(AuditoriaLog.builder()
                .usuario(operador)
                .modulo("CORTES / RETAZOS")
                .accion("EJECUCION_CORTE_" + tipoSobrante.name())
                .detalle(String.format("Lote %s cortado a %.2f m para %s. Sobrante: %.2f m -> %s (Scrap: %.2f kg).",
                        lote.getCodigoLote(), request.getLongitudRequeridaM(), otDestino.getCodigoOt(),
                        sobranteM, tipoSobrante.name(), scrapGeneradoKg))
                .fechaHora(LocalDateTime.now())
                .build());

        return toCorteResponseDTO(corteGuardado, retazoCreado, mensajeResultado);
    }

    @Override
    @Transactional(readOnly = true)
    public ScrapAcumuladoResponseDTO obtenerScrapAcumulado() {
        Double totalScrap = Optional.ofNullable(registroCorteRepository.sumScrapAcumuladoKg()).orElse(0.0);
        List<RegistroCorte> cortes = registroCorteRepository.findAllByOrderByFechaCorteDesc();
        long cantidadConScrap = cortes.stream()
                .filter(c -> c.getTipoSobrante() == TipoSobrante.SCRAP && c.getScrapGeneradoKg() != null && c.getScrapGeneradoKg() > 0)
                .count();

        List<RegistroCorteResponseDTO> historial = cortes.stream()
                .map(c -> toCorteResponseDTO(c, null, null))
                .collect(Collectors.toList());

        return ScrapAcumuladoResponseDTO.builder()
                .totalScrapAcumuladoKg(totalScrap)
                .cantidadCortesConScrap(cantidadConScrap)
                .umbralMinimoRetazoM(obtenerUmbralMinRetazo())
                .historialCortes(historial)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RetazoUtilResponseDTO> listarRetazos() {
        return retazoUtilRepository.findAll()
                .stream()
                .map(this::toRetazoResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RetazoUtilResponseDTO reasignarRetazo(Long retazoId, ReasignarRetazoRequestDTO request) {
        Objects.requireNonNull(retazoId, "El ID no puede ser nulo");
        RetazoUtil retazo = retazoUtilRepository.findById(retazoId)
                .orElseThrow(() -> new ResourceNotFoundException("Retazo útil no encontrado con ID: " + retazoId));

        OrdenTrabajo ot = ordenTrabajoRepository.findById(request.getOtAsignadaId())
                .orElseThrow(() -> new ResourceNotFoundException("Orden de Trabajo no encontrada con ID: " + request.getOtAsignadaId()));

        retazo.setOtAsignada(ot);
        retazo.setEstado(EstadoRetazo.ASIGNADO);
        RetazoUtil actualizado = retazoUtilRepository.save(retazo);

        String usuario = (request.getUsuarioResponsable() != null && !request.getUsuarioResponsable().isBlank())
                ? request.getUsuarioResponsable()
                : "almacen";

        auditoriaLogRepository.save(AuditoriaLog.builder()
                .usuario(usuario)
                .modulo("RETAZOS")
                .accion("REASIGNACION_RETAZO_OT")
                .detalle(String.format("Retazo %s (Colada %s, %.2f m) asignado a Orden de Trabajo %s (%s).",
                        actualizado.getCodigoHijo(), actualizado.getColadaOriginal(),
                        actualizado.getLongitudRemanenteM(), ot.getCodigoOt(), ot.getNombreProyecto()))
                .fechaHora(LocalDateTime.now())
                .build());

        return toRetazoResponseDTO(actualizado);
    }

    private double obtenerUmbralMinRetazo() {
        if (parametroSistemaRepository == null) {
            return 1.50;
        }
        return parametroSistemaRepository.findById("longitud_min_retazo")
                .map(ParametroSistema::getValor)
                .map(val -> {
                    try {
                        return Double.parseDouble(val.trim());
                    } catch (NumberFormatException e) {
                        return 1.50;
                    }
                })
                .orElse(1.50);
    }

    private RetazoUtilResponseDTO toRetazoResponseDTO(RetazoUtil r) {
        return RetazoUtilResponseDTO.builder()
                .id(r.getId())
                .codigoHijo(r.getCodigoHijo())
                .lotePadreId(r.getLotePadre() != null ? r.getLotePadre().getId() : null)
                .codigoLotePadre(r.getLotePadre() != null ? r.getLotePadre().getCodigoLote() : null)
                .coladaOriginal(r.getColadaOriginal())
                .tipoPerfil(r.getTipoPerfil())
                .normaAstm(r.getNormaAstm())
                .longitudRemanenteM(r.getLongitudRemanenteM())
                .pesoEstimadoKg(r.getPesoEstimadoKg())
                .estado(r.getEstado())
                .otAsignadaId(r.getOtAsignada() != null ? r.getOtAsignada().getId() : null)
                .codigoOtAsignada(r.getOtAsignada() != null ? r.getOtAsignada().getCodigoOt() : null)
                .nombreProyectoOt(r.getOtAsignada() != null ? r.getOtAsignada().getNombreProyecto() : null)
                .fechaGeneracion(r.getFechaGeneracion())
                .build();
    }

    private RegistroCorteResponseDTO toCorteResponseDTO(RegistroCorte c, RetazoUtil retazo, String mensaje) {
        return RegistroCorteResponseDTO.builder()
                .id(c.getId())
                .loteOrigenId(c.getLoteOrigen() != null ? c.getLoteOrigen().getId() : null)
                .codigoLoteOrigen(c.getLoteOrigen() != null ? c.getLoteOrigen().getCodigoLote() : null)
                .coladaHeatNumber(c.getLoteOrigen() != null ? c.getLoteOrigen().getColadaHeatNumber() : null)
                .otDestinoId(c.getOtDestino() != null ? c.getOtDestino().getId() : null)
                .codigoOtDestino(c.getOtDestino() != null ? c.getOtDestino().getCodigoOt() : null)
                .nombreProyectoOt(c.getOtDestino() != null ? c.getOtDestino().getNombreProyecto() : null)
                .longitudRequeridaM(c.getLongitudRequeridaM())
                .sobranteM(c.getSobranteM())
                .tipoSobrante(c.getTipoSobrante())
                .scrapGeneradoKg(c.getScrapGeneradoKg())
                .retazoGenerado(retazo != null ? toRetazoResponseDTO(retazo) : null)
                .ejecutadoPor(c.getEjecutadoPor())
                .fechaCorte(c.getFechaCorte())
                .mensajeResultado(mensaje)
                .build();
    }
}
