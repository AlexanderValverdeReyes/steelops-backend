package com.echeverria.steelops.service.impl;

import com.echeverria.steelops.dto.request.ImportacionRequestDTO;
import com.echeverria.steelops.dto.response.ExpedienteImportacionResponseDTO;
import com.echeverria.steelops.dto.response.ImportacionResponseDTO;
import com.echeverria.steelops.exception.BusinessRuleException;
import com.echeverria.steelops.exception.ResourceNotFoundException;
import com.echeverria.steelops.model.AuditoriaLog;
import com.echeverria.steelops.model.Importacion;
import com.echeverria.steelops.model.LoteInventario;
import com.echeverria.steelops.model.ParametroSistema;
import com.echeverria.steelops.model.enums.EstadoAduanero;
import com.echeverria.steelops.model.enums.EstadoQa;
import com.echeverria.steelops.repository.AuditoriaLogRepository;
import com.echeverria.steelops.repository.ImportacionRepository;
import com.echeverria.steelops.repository.LoteInventarioRepository;
import com.echeverria.steelops.repository.ParametroSistemaRepository;
import com.echeverria.steelops.service.ImportacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@SuppressWarnings("null")
public class ImportacionServiceImpl implements ImportacionService {

    private final ImportacionRepository importacionRepository;
    private final LoteInventarioRepository loteInventarioRepository;
    private final AuditoriaLogRepository auditoriaLogRepository;
    private final ParametroSistemaRepository parametroSistemaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ImportacionResponseDTO> listarTodas() {
        int umbral = obtenerUmbralAduana();
        return importacionRepository.findAll()
                .stream()
                .map(imp -> toResponseDTO(imp, umbral))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImportacionResponseDTO crearImportacion(ImportacionRequestDTO request, String usuarioActual) {
        String codigo = (request.getCodigoImp() != null && !request.getCodigoImp().isBlank())
                ? request.getCodigoImp().trim().toUpperCase()
                : String.format("IMP-%03d", importacionRepository.count() + 1);

        if (importacionRepository.findByCodigoImp(codigo).isPresent()) {
            throw new BusinessRuleException("Ya existe una importación registrada con el código: " + codigo);
        }

        String dua = (request.getDua() != null && !request.getDua().isBlank())
                ? request.getDua().trim()
                : "118-2026-10-" + (105000 + importacionRepository.count() + 1);

        String bl = (request.getBl() != null && !request.getBl().isBlank())
                ? request.getBl().trim()
                : "MAEU-2026-" + (8800 + importacionRepository.count() + 1);

        Importacion nueva = Importacion.builder()
                .codigoImp(codigo)
                .proveedor(request.getProveedor())
                .paisOrigen(request.getPaisOrigen())
                .tipoMaterial(request.getTipoMaterial())
                .normaAstm(request.getNormaAstm())
                .toneladas(request.getToneladas())
                .estadoAduanero(EstadoAduanero.TRANSITO_MARITIMO)
                .diasEnPuerto(request.getDiasEnPuerto() != null ? request.getDiasEnPuerto() : 0)
                .dua(dua)
                .bl(bl)
                .incoterm(request.getIncoterm().toUpperCase())
                .fechaRegistro(LocalDateTime.now())
                .build();

        Importacion guardada = importacionRepository.save(nueva);

        auditoriaLogRepository.save(AuditoriaLog.builder()
                .usuario(usuarioActual != null ? usuarioActual : "sistema")
                .modulo("IMPORTACIONES")
                .accion("REGISTRO_EMBARQUE")
                .detalle(String.format("Embarque %s registrado en TRANSITO_MARITIMO (%s - %.1f T, %s)",
                        guardada.getCodigoImp(), guardada.getProveedor(), guardada.getToneladas(), guardada.getTipoMaterial()))
                .fechaHora(LocalDateTime.now())
                .build());

        return toResponseDTO(guardada, obtenerUmbralAduana());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImportacionResponseDTO avanzarEstado(Long id, String usuarioActual) {
        Objects.requireNonNull(id, "El ID no puede ser nulo");
        Importacion importacion = importacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Importación no encontrada con ID: " + id));

        EstadoAduanero estadoAnterior = importacion.getEstadoAduanero();
        EstadoAduanero nuevoEstado;

        switch (estadoAnterior) {
            case TRANSITO_MARITIMO -> {
                nuevoEstado = EstadoAduanero.ADUANA_AGENTE;
                if (importacion.getDiasEnPuerto() == null || importacion.getDiasEnPuerto() == 0) {
                    importacion.setDiasEnPuerto(1);
                }
            }
            case ADUANA_AGENTE -> nuevoEstado = EstadoAduanero.DESCARGA_PATIO;
            case DESCARGA_PATIO -> nuevoEstado = EstadoAduanero.CONCLUIDO;
            case CONCLUIDO -> throw new BusinessRuleException(
                    "La importación " + importacion.getCodigoImp() + " ya se encuentra en estado CONCLUIDO y no puede avanzar más.");
            default -> throw new BusinessRuleException("Estado aduanero no válido: " + estadoAnterior);
        }

        importacion.setEstadoAduanero(nuevoEstado);
        Importacion actualizada = importacionRepository.save(importacion);

        // Regla automática crítica: Al pasar a DESCARGA_PATIO se genera automáticamente LoteInventario en CUARENTENA
        if (nuevoEstado == EstadoAduanero.DESCARGA_PATIO) {
            long correlativoLote = loteInventarioRepository.count() + 1;
            String codigoLoteGenerado = String.format("STK-%03d", correlativoLote);
            String coladaGenerada = String.format("HT-%d", 85000 + correlativoLote);
            double pesoTotalKg = actualizada.getToneladas() != null ? actualizada.getToneladas() * 1000.0 : 10000.0;

            LoteInventario loteCuarentena = LoteInventario.builder()
                    .codigoLote(codigoLoteGenerado)
                    .tipoPerfil(actualizada.getTipoMaterial())
                    .normaAstm(actualizada.getNormaAstm())
                    .coladaHeatNumber(coladaGenerada)
                    .longitudInicialM(12.0)
                    .longitudDisponibleM(12.0)
                    .pesoInicialKg(pesoTotalKg)
                    .pesoDisponibleKg(pesoTotalKg)
                    .ubicacionPatio("Bahía A")
                    .estadoQa(EstadoQa.CUARENTENA)
                    .mtrAdjunto(false)
                    .importacion(actualizada)
                    .build();

            loteInventarioRepository.save(loteCuarentena);

            auditoriaLogRepository.save(AuditoriaLog.builder()
                    .usuario(usuarioActual != null ? usuarioActual : "logistica")
                    .modulo("IMPORTACIONES / QA-QC")
                    .accion("DESCARGA_PATIO_AUTO_LOTE")
                    .detalle(String.format("Embarque %s avanzó a DESCARGA_PATIO. Lote %s (Colada %s, %.0f kg) creado automáticamente en CUARENTENA.",
                            actualizada.getCodigoImp(), codigoLoteGenerado, coladaGenerada, pesoTotalKg))
                    .fechaHora(LocalDateTime.now())
                    .build());
        } else {
            auditoriaLogRepository.save(AuditoriaLog.builder()
                    .usuario(usuarioActual != null ? usuarioActual : "logistica")
                    .modulo("IMPORTACIONES")
                    .accion("AVANCE_KANBAN_ADUANA")
                    .detalle(String.format("Embarque %s avanzó de %s a %s.",
                            actualizada.getCodigoImp(), estadoAnterior.name(), nuevoEstado.name()))
                    .fechaHora(LocalDateTime.now())
                    .build());
        }

        return toResponseDTO(actualizada, obtenerUmbralAduana());
    }

    @Override
    @Transactional(readOnly = true)
    public ExpedienteImportacionResponseDTO obtenerExpediente(Long id) {
        Objects.requireNonNull(id, "El ID no puede ser nulo");
        Importacion imp = importacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Importación no encontrada con ID: " + id));

        double valorEstimadoUsd = (imp.getToneladas() != null ? imp.getToneladas() : 0.0) * 920.0;

        return ExpedienteImportacionResponseDTO.builder()
                .importacionId(imp.getId())
                .codigoImp(imp.getCodigoImp())
                .proveedor(imp.getProveedor())
                .paisOrigen(imp.getPaisOrigen())
                .tipoMaterial(imp.getTipoMaterial())
                .normaAstm(imp.getNormaAstm())
                .toneladas(imp.getToneladas())
                .estadoAduanero(imp.getEstadoAduanero())
                .incoterm(imp.getIncoterm())
                .dua(imp.getDua())
                .bl(imp.getBl())
                .packingList("PKL-2026-" + imp.getCodigoImp())
                .facturaCif("INV-" + imp.getIncoterm() + "-2026-" + imp.getCodigoImp())
                .valorEstimadoUsd(valorEstimadoUsd)
                .puertoDestino("Puerto del Callao - Muelle Norte / Sur (Lima, Perú)")
                .agenteAduanal("Ransa Comercial S.A. - Agencia de Aduana Callao")
                .checklistDocumental(Arrays.asList(
                        "Declaración Aduanera de Mercancías (DAM / DUA): " + imp.getDua(),
                        "Bill of Lading (Conocimiento de Embarque Marítimo): " + imp.getBl(),
                        "Packing List Detallado de Perfiles y Coladas: PKL-2026-" + imp.getCodigoImp(),
                        "Factura Comercial Internacional (" + imp.getIncoterm() + "): INV-2026-" + imp.getCodigoImp(),
                        "Certificado de Origen y Póliza de Seguro Marítimo vigentes"
                ))
                .build();
    }

    private ImportacionResponseDTO toResponseDTO(Importacion imp, int umbralAduana) {
        boolean enRiesgo = imp.getEstadoAduanero() == EstadoAduanero.ADUANA_AGENTE
                && imp.getDiasEnPuerto() != null
                && imp.getDiasEnPuerto() > umbralAduana;

        return ImportacionResponseDTO.builder()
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
                .enRiesgoDemora(enRiesgo)
                .build();
    }

    private int obtenerUmbralAduana() {
        if (parametroSistemaRepository == null) {
            return 3;
        }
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
