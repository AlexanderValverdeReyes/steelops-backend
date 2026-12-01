package com.echeverria.steelops.service.impl;

import com.echeverria.steelops.dto.request.ConfiguracionUpdateRequestDTO;
import com.echeverria.steelops.dto.response.ConfiguracionResponseDTO;
import com.echeverria.steelops.model.AuditoriaLog;
import com.echeverria.steelops.model.ParametroSistema;
import com.echeverria.steelops.repository.AuditoriaLogRepository;
import com.echeverria.steelops.repository.ParametroSistemaRepository;
import com.echeverria.steelops.service.ConfiguracionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@SuppressWarnings("null")
public class ConfiguracionServiceImpl implements ConfiguracionService {

    private final ParametroSistemaRepository parametroSistemaRepository;
    private final AuditoriaLogRepository auditoriaLogRepository;

    @Override
    @Transactional(readOnly = true)
    public ConfiguracionResponseDTO obtenerConfiguracion() {
        List<ParametroSistema> lista = parametroSistemaRepository.findAll();
        Map<String, String> mapa = new LinkedHashMap<>();
        for (ParametroSistema p : lista) {
            mapa.put(p.getClave(), p.getValor());
        }

        Integer diasAlerta = parseIntOrDefault(mapa.get("dias_alerta_aduana"), 3);
        Double longitudMinRetazo = parseDoubleOrDefault(mapa.get("longitud_min_retazo"), 1.50);
        String almacenActivo = mapa.getOrDefault("almacen_activo", "Patio Principal - Lima, Perú");
        String empresaNombre = mapa.getOrDefault("empresa_nombre", "Echeverría Izquierdo S.A.");

        return ConfiguracionResponseDTO.builder()
                .diasAlertaAduana(diasAlerta)
                .longitudMinRetazo(longitudMinRetazo)
                .almacenActivo(almacenActivo)
                .empresaNombre(empresaNombre)
                .parametros(mapa)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ConfiguracionResponseDTO actualizarConfiguracion(ConfiguracionUpdateRequestDTO request, String usuarioActual) {
        guardarOActualizarParametro("dias_alerta_aduana", String.valueOf(request.getDiasAlertaAduana()),
                "Umbral máximo de días en puerto antes de disparar alerta de sobreestadía aduanera");
        guardarOActualizarParametro("longitud_min_retazo", String.format(java.util.Locale.US, "%.2f", request.getLongitudMinRetazo()),
                "Longitud mínima en metros para catalogar un sobrante de corte como Retazo Útil en vez de Scrap");
        guardarOActualizarParametro("almacen_activo", request.getAlmacenActivo().trim(),
                "Sede de almacén y patio estructural activo de operaciones");
        guardarOActualizarParametro("empresa_nombre", request.getEmpresaNombre().trim(),
                "Razón social corporativa del sistema WMS");

        auditoriaLogRepository.save(AuditoriaLog.builder()
                .usuario(usuarioActual != null ? usuarioActual : "admin")
                .modulo("CONFIGURACION")
                .accion("ACTUALIZACION_PARAMETROS")
                .detalle(String.format("Parámetros actualizados: dias_alerta_aduana=%d, longitud_min_retazo=%.2f m, almacen_activo='%s', empresa_nombre='%s'",
                        request.getDiasAlertaAduana(), request.getLongitudMinRetazo(), request.getAlmacenActivo(), request.getEmpresaNombre()))
                .fechaHora(LocalDateTime.now())
                .build());

        return obtenerConfiguracion();
    }

    private void guardarOActualizarParametro(String clave, String valor, String descripcion) {
        Objects.requireNonNull(clave, "El ID no puede ser nulo");
        ParametroSistema param = parametroSistemaRepository.findById(clave)
                .orElseGet(() -> ParametroSistema.builder()
                        .clave(clave)
                        .descripcion(descripcion)
                        .build());
        param.setValor(valor);
        if (param.getDescripcion() == null) {
            param.setDescripcion(descripcion);
        }
        parametroSistemaRepository.save(param);
    }

    private Integer parseIntOrDefault(String val, int defaultVal) {
        if (val == null) return defaultVal;
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }

    private Double parseDoubleOrDefault(String val, double defaultVal) {
        if (val == null) return defaultVal;
        try {
            return Double.parseDouble(val.trim());
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }
}
