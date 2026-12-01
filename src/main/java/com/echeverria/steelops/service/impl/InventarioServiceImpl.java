package com.echeverria.steelops.service.impl;

import com.echeverria.steelops.dto.response.LoteInventarioResponseDTO;
import com.echeverria.steelops.model.LoteInventario;
import com.echeverria.steelops.model.enums.EstadoQa;
import com.echeverria.steelops.repository.LoteInventarioRepository;
import com.echeverria.steelops.service.InventarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventarioServiceImpl implements InventarioService {

    private final LoteInventarioRepository loteInventarioRepository;

    @Override
    @Transactional(readOnly = true)
    public List<LoteInventarioResponseDTO> listarInventario(String search, String ubicacion, EstadoQa estadoQa) {
        return loteInventarioRepository.buscarConFiltros(search, ubicacion, estadoQa)
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportarInventarioCsv() {
        List<LoteInventario> lotes = loteInventarioRepository.findAll();
        StringBuilder sb = new StringBuilder();
        sb.append("ID,Codigo_Lote,Tipo_Perfil,Norma_ASTM,Colada_HeatNumber,Longitud_Inicial_M,Longitud_Disponible_M,Peso_Inicial_Kg,Peso_Disponible_Kg,Ubicacion_Patio,Estado_QA,MTR_Adjunto,Codigo_Importacion,OT_Asignada\n");

        for (LoteInventario l : lotes) {
            sb.append(String.format(Locale.US, "%d,\"%s\",\"%s\",\"%s\",\"%s\",%.2f,%.2f,%.2f,%.2f,\"%s\",%s,%s,\"%s\",\"%s\"\n",
                    l.getId(),
                    escapeCsv(l.getCodigoLote()),
                    escapeCsv(l.getTipoPerfil()),
                    escapeCsv(l.getNormaAstm()),
                    escapeCsv(l.getColadaHeatNumber()),
                    l.getLongitudInicialM() != null ? l.getLongitudInicialM() : 0.0,
                    l.getLongitudDisponibleM() != null ? l.getLongitudDisponibleM() : 0.0,
                    l.getPesoInicialKg() != null ? l.getPesoInicialKg() : 0.0,
                    l.getPesoDisponibleKg() != null ? l.getPesoDisponibleKg() : 0.0,
                    escapeCsv(l.getUbicacionPatio()),
                    l.getEstadoQa() != null ? l.getEstadoQa().name() : "",
                    Boolean.TRUE.equals(l.getMtrAdjunto()) ? "SI" : "NO",
                    l.getImportacion() != null ? escapeCsv(l.getImportacion().getCodigoImp()) : "N/A",
                    l.getOtAsignada() != null ? escapeCsv(l.getOtAsignada().getCodigoOt()) : "SIN_ASIGNAR"
            ));
        }

        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\"", "\"\"");
    }

    private LoteInventarioResponseDTO toResponseDTO(LoteInventario lote) {
        return LoteInventarioResponseDTO.builder()
                .id(lote.getId())
                .codigoLote(lote.getCodigoLote())
                .tipoPerfil(lote.getTipoPerfil())
                .normaAstm(lote.getNormaAstm())
                .coladaHeatNumber(lote.getColadaHeatNumber())
                .longitudInicialM(lote.getLongitudInicialM())
                .longitudDisponibleM(lote.getLongitudDisponibleM())
                .pesoInicialKg(lote.getPesoInicialKg())
                .pesoDisponibleKg(lote.getPesoDisponibleKg())
                .ubicacionPatio(lote.getUbicacionPatio())
                .estadoQa(lote.getEstadoQa())
                .mtrAdjunto(lote.getMtrAdjunto())
                .importacionId(lote.getImportacion() != null ? lote.getImportacion().getId() : null)
                .codigoImp(lote.getImportacion() != null ? lote.getImportacion().getCodigoImp() : null)
                .otAsignadaId(lote.getOtAsignada() != null ? lote.getOtAsignada().getId() : null)
                .codigoOtAsignada(lote.getOtAsignada() != null ? lote.getOtAsignada().getCodigoOt() : null)
                .nombreProyectoOt(lote.getOtAsignada() != null ? lote.getOtAsignada().getNombreProyecto() : null)
                .build();
    }
}
