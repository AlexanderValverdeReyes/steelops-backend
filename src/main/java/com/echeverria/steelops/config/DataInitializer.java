package com.echeverria.steelops.config;

import com.echeverria.steelops.model.*;
import com.echeverria.steelops.model.enums.*;
import com.echeverria.steelops.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
@SuppressWarnings("null")
public class DataInitializer implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final ParametroSistemaRepository parametroSistemaRepository;
    private final ImportacionRepository importacionRepository;
    private final OrdenTrabajoRepository ordenTrabajoRepository;
    private final LoteInventarioRepository loteInventarioRepository;
    private final InspeccionQaQcRepository inspeccionQaQcRepository;
    private final RetazoUtilRepository retazoUtilRepository;
    private final RegistroCorteRepository registroCorteRepository;
    private final DespachoRepository despachoRepository;
    private final AuditoriaLogRepository auditoriaLogRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (rolRepository.count() > 0) {
            return;
        }

        // 1. Roles y 4 Usuarios Corporativos (Contraseña: Password123!)
        Rol rolAdmin = rolRepository.save(Rol.builder()
                .nombre(RolNombre.ROLE_ADMIN)
                .descripcion("Administrador General TI y Operaciones SteelOps WMS")
                .build());
        Rol rolLogistica = rolRepository.save(Rol.builder()
                .nombre(RolNombre.ROLE_LOGISTICA)
                .descripcion("Especialista en Comercio Exterior, Aduanas e Importaciones")
                .build());
        Rol rolQaqc = rolRepository.save(Rol.builder()
                .nombre(RolNombre.ROLE_QA_QC)
                .descripcion("Inspector de Aseguramiento y Control de Calidad Metalúrgica")
                .build());
        Rol rolAlmacen = rolRepository.save(Rol.builder()
                .nombre(RolNombre.ROLE_ALMACEN)
                .descripcion("Supervisor de Patio Estructural, Corte CNC y Despachos")
                .build());

        String encodedPwd = passwordEncoder.encode("Password123!");

        usuarioRepository.saveAll(Arrays.asList(
                Usuario.builder()
                        .username("admin")
                        .password(encodedPwd)
                        .nombreCompleto("Ing. Carlos Mendoza Ríos")
                        .cargo("Gerente de Operaciones y Sistemas WMS")
                        .activo(true)
                        .rol(rolAdmin)
                        .build(),
                Usuario.builder()
                        .username("logistica")
                        .password(encodedPwd)
                        .nombreCompleto("Lic. Valeria Paredes Soto")
                        .cargo("Jefa de Importaciones y Tráfico Aduanero")
                        .activo(true)
                        .rol(rolLogistica)
                        .build(),
                Usuario.builder()
                        .username("qaqc")
                        .password(encodedPwd)
                        .nombreCompleto("Ing. Roberto Salazar Quispe")
                        .cargo("Inspector Principal QA/QC - Nivel II")
                        .activo(true)
                        .rol(rolQaqc)
                        .build(),
                Usuario.builder()
                        .username("almacen")
                        .password(encodedPwd)
                        .nombreCompleto("Téc. Jorge Huamán Chávez")
                        .cargo("Supervisor de Patio Principal - Lima")
                        .activo(true)
                        .rol(rolAlmacen)
                        .build()
        ));

        // 2. Parámetros Iniciales del Sistema (2026)
        parametroSistemaRepository.saveAll(Arrays.asList(
                ParametroSistema.builder()
                        .clave("dias_alerta_aduana")
                        .valor("3")
                        .descripcion("Umbral máximo de días en puerto antes de disparar alerta de sobreestadía aduanera")
                        .build(),
                ParametroSistema.builder()
                        .clave("longitud_min_retazo")
                        .valor("1.50")
                        .descripcion("Longitud mínima en metros para catalogar un sobrante de corte como Retazo Útil en vez de Scrap")
                        .build(),
                ParametroSistema.builder()
                        .clave("almacen_activo")
                        .valor("Patio Principal - Lima, Perú")
                        .descripcion("Sede de almacén y patio estructural activo de operaciones")
                        .build(),
                ParametroSistema.builder()
                        .clave("empresa_nombre")
                        .valor("Echeverría Izquierdo S.A.")
                        .descripcion("Razón social corporativa del sistema WMS")
                        .build()
        ));

        // 3. Órdenes de Trabajo Activas (3 OTs)
        OrdenTrabajo ot0045 = ordenTrabajoRepository.save(OrdenTrabajo.builder()
                .codigoOt("OT-0045")
                .nombreProyecto("Parque Eólico Punta Lomitas")
                .cliente("ENGIE Energía Perú S.A.")
                .estado("ACTIVA")
                .build());

        OrdenTrabajo ot0102 = ordenTrabajoRepository.save(OrdenTrabajo.builder()
                .codigoOt("OT-0102")
                .nombreProyecto("Puente Grúa Nave B")
                .cliente("Compañía Minera Antamina S.A.")
                .estado("EN_FABRICACION")
                .build());

        OrdenTrabajo ot0118 = ordenTrabajoRepository.save(OrdenTrabajo.builder()
                .codigoOt("OT-0118")
                .nombreProyecto("Nave Industrial Lurín")
                .cliente("Echeverría Izquierdo Montajes Industriales S.A.")
                .estado("ACTIVA")
                .build());

        // 4. Importaciones (IMP-001 a IMP-006) distribuidas en las 4 etapas del Kanban (Año 2026)
        Importacion imp001 = importacionRepository.save(Importacion.builder()
                .codigoImp("IMP-001")
                .proveedor("Gerdau Corsa")
                .paisOrigen("Brasil")
                .tipoMaterial("Viga W12x26")
                .normaAstm("ASTM A572 Gr.50")
                .toneladas(48.0)
                .estadoAduanero(EstadoAduanero.CONCLUIDO)
                .diasEnPuerto(2)
                .dua("118-2026-10-014521")
                .bl("MAEU-2026-7741")
                .incoterm("CIF")
                .fechaRegistro(LocalDateTime.of(2026, 2, 10, 8, 30))
                .build());

        Importacion imp002 = importacionRepository.save(Importacion.builder()
                .codigoImp("IMP-002")
                .proveedor("POSCO Steel Int.")
                .paisOrigen("Corea del Sur")
                .tipoMaterial("Plancha 12mm")
                .normaAstm("ASTM A36")
                .toneladas(36.0)
                .estadoAduanero(EstadoAduanero.CONCLUIDO)
                .diasEnPuerto(3)
                .dua("118-2026-10-019834")
                .bl("HDMU-2026-8812")
                .incoterm("CIF")
                .fechaRegistro(LocalDateTime.of(2026, 2, 18, 10, 15))
                .build());

        Importacion imp003 = importacionRepository.save(Importacion.builder()
                .codigoImp("IMP-003")
                .proveedor("ArcelorMittal España")
                .paisOrigen("España")
                .tipoMaterial("Viga IPE 200")
                .normaAstm("ASTM A36")
                .toneladas(28.5)
                .estadoAduanero(EstadoAduanero.DESCARGA_PATIO)
                .diasEnPuerto(2)
                .dua("118-2026-10-024110")
                .bl("MSCU-2026-9034")
                .incoterm("FOB")
                .fechaRegistro(LocalDateTime.of(2026, 3, 2, 9, 0))
                .build());

        importacionRepository.save(Importacion.builder()
                .codigoImp("IMP-004")
                .proveedor("Baosteel Group")
                .paisOrigen("China")
                .tipoMaterial("Columna HSS 200x200x8")
                .normaAstm("ASTM A572 Gr.50")
                .toneladas(54.0)
                .estadoAduanero(EstadoAduanero.ADUANA_AGENTE)
                .diasEnPuerto(6) // Supera umbral de 3 días -> Dispara Alerta Reactiva
                .dua("118-2026-10-031209")
                .bl("COSU-2026-9450")
                .incoterm("CIF")
                .fechaRegistro(LocalDateTime.of(2026, 3, 8, 14, 20))
                .build());

        importacionRepository.save(Importacion.builder()
                .codigoImp("IMP-005")
                .proveedor("CAP Acero Huachipato")
                .paisOrigen("Chile")
                .tipoMaterial("Viga W14x30")
                .normaAstm("ASTM A572 Gr.50")
                .toneladas(32.0)
                .estadoAduanero(EstadoAduanero.ADUANA_AGENTE)
                .diasEnPuerto(5) // Supera umbral de 3 días -> Dispara Alerta Reactiva
                .dua("118-2026-10-035690")
                .bl("HLCU-2026-9611")
                .incoterm("CFR")
                .fechaRegistro(LocalDateTime.of(2026, 3, 11, 11, 45))
                .build());

        importacionRepository.save(Importacion.builder()
                .codigoImp("IMP-006")
                .proveedor("Nippon Steel Corp.")
                .paisOrigen("Japón")
                .tipoMaterial("Plancha Estructural 20mm")
                .normaAstm("ASTM A572 Gr.50")
                .toneladas(65.0)
                .estadoAduanero(EstadoAduanero.TRANSITO_MARITIMO)
                .diasEnPuerto(0)
                .dua("118-2026-10-040112")
                .bl("NYKU-2026-9902")
                .incoterm("CIF")
                .fechaRegistro(LocalDateTime.of(2026, 3, 15, 16, 10))
                .build());

        // 5. 8 Lotes de Inventario en Patio (Mezcla de LIBERADO con MTR y CUARENTENA sin MTR)
        LoteInventario stk001 = loteInventarioRepository.save(LoteInventario.builder()
                .codigoLote("STK-001")
                .tipoPerfil("Viga W12x26")
                .normaAstm("ASTM A572 Gr.50")
                .coladaHeatNumber("HT-77812")
                .longitudInicialM(12.0)
                .longitudDisponibleM(12.0)
                .pesoInicialKg(14500.0)
                .pesoDisponibleKg(14500.0)
                .ubicacionPatio("Bahía A")
                .estadoQa(EstadoQa.LIBERADO)
                .mtrAdjunto(true)
                .importacion(imp001)
                .otAsignada(ot0045)
                .build());

        LoteInventario stk002 = loteInventarioRepository.save(LoteInventario.builder()
                .codigoLote("STK-002")
                .tipoPerfil("Viga W12x26")
                .normaAstm("ASTM A572 Gr.50")
                .coladaHeatNumber("HT-77819")
                .longitudInicialM(12.0)
                .longitudDisponibleM(8.5)
                .pesoInicialKg(12000.0)
                .pesoDisponibleKg(8500.0)
                .ubicacionPatio("Bahía A")
                .estadoQa(EstadoQa.LIBERADO)
                .mtrAdjunto(true)
                .importacion(imp001)
                .otAsignada(ot0045)
                .build());

        LoteInventario stk003 = loteInventarioRepository.save(LoteInventario.builder()
                .codigoLote("STK-003")
                .tipoPerfil("Plancha 12mm")
                .normaAstm("ASTM A36")
                .coladaHeatNumber("HT-81234")
                .longitudInicialM(12.0)
                .longitudDisponibleM(12.0)
                .pesoInicialKg(18000.0)
                .pesoDisponibleKg(18000.0)
                .ubicacionPatio("Bahía B")
                .estadoQa(EstadoQa.LIBERADO)
                .mtrAdjunto(true)
                .importacion(imp002)
                .otAsignada(ot0102)
                .build());

        LoteInventario stk004 = loteInventarioRepository.save(LoteInventario.builder()
                .codigoLote("STK-004")
                .tipoPerfil("Plancha 12mm")
                .normaAstm("ASTM A36")
                .coladaHeatNumber("HT-81290")
                .longitudInicialM(12.0)
                .longitudDisponibleM(9.0)
                .pesoInicialKg(18000.0)
                .pesoDisponibleKg(13500.0)
                .ubicacionPatio("Bahía B")
                .estadoQa(EstadoQa.LIBERADO)
                .mtrAdjunto(true)
                .importacion(imp002)
                .otAsignada(ot0102)
                .build());

        LoteInventario stk005 = loteInventarioRepository.save(LoteInventario.builder()
                .codigoLote("STK-005")
                .tipoPerfil("Viga IPE 200")
                .normaAstm("ASTM A36")
                .coladaHeatNumber("HT-80124")
                .longitudInicialM(12.0)
                .longitudDisponibleM(12.0)
                .pesoInicialKg(11200.0)
                .pesoDisponibleKg(11200.0)
                .ubicacionPatio("Racks")
                .estadoQa(EstadoQa.LIBERADO)
                .mtrAdjunto(true)
                .importacion(imp003)
                .otAsignada(ot0118)
                .build());

        LoteInventario stk006 = loteInventarioRepository.save(LoteInventario.builder()
                .codigoLote("STK-006")
                .tipoPerfil("Columna HSS")
                .normaAstm("ASTM A572 Gr.50")
                .coladaHeatNumber("HT-82410")
                .longitudInicialM(12.0)
                .longitudDisponibleM(12.0)
                .pesoInicialKg(15800.0)
                .pesoDisponibleKg(15800.0)
                .ubicacionPatio("Racks")
                .estadoQa(EstadoQa.LIBERADO)
                .mtrAdjunto(true)
                .importacion(imp001)
                .otAsignada(null)
                .build());

        loteInventarioRepository.save(LoteInventario.builder()
                .codigoLote("STK-007")
                .tipoPerfil("Viga IPE 200")
                .normaAstm("ASTM A36")
                .coladaHeatNumber("HT-83901")
                .longitudInicialM(12.0)
                .longitudDisponibleM(12.0)
                .pesoInicialKg(9600.0)
                .pesoDisponibleKg(9600.0)
                .ubicacionPatio("Bahía A")
                .estadoQa(EstadoQa.CUARENTENA)
                .mtrAdjunto(false)
                .importacion(imp003)
                .otAsignada(null)
                .build());

        loteInventarioRepository.save(LoteInventario.builder()
                .codigoLote("STK-008")
                .tipoPerfil("Columna HSS")
                .normaAstm("ASTM A572 Gr.50")
                .coladaHeatNumber("HT-84512")
                .longitudInicialM(12.0)
                .longitudDisponibleM(12.0)
                .pesoInicialKg(10900.0)
                .pesoDisponibleKg(10900.0)
                .ubicacionPatio("Bahía B")
                .estadoQa(EstadoQa.CUARENTENA)
                .mtrAdjunto(false)
                .importacion(imp003)
                .otAsignada(null)
                .build());

        // 6. Inspecciones QA/QC para los lotes LIBERADOS
        inspeccionQaQcRepository.saveAll(Arrays.asList(
                InspeccionQaQc.builder()
                        .lote(stk001)
                        .inspectorResponsable("Ing. Roberto Salazar Quispe")
                        .resultado("APROBADO")
                        .carbonoPct(0.18)
                        .manganesoPct(1.22)
                        .limiteFluenciaMpa(365.0)
                        .observacionesRnc("Certificado MTR Gerdau validado según ASTM A572 Gr.50.")
                        .fechaInspeccion(LocalDateTime.of(2026, 2, 14, 11, 20))
                        .build(),
                InspeccionQaQc.builder()
                        .lote(stk002)
                        .inspectorResponsable("Ing. Roberto Salazar Quispe")
                        .resultado("APROBADO")
                        .carbonoPct(0.19)
                        .manganesoPct(1.25)
                        .limiteFluenciaMpa(370.0)
                        .observacionesRnc("Propiedades mecánicas y químicas conformes.")
                        .fechaInspeccion(LocalDateTime.of(2026, 2, 14, 15, 40))
                        .build(),
                InspeccionQaQc.builder()
                        .lote(stk003)
                        .inspectorResponsable("Ing. Roberto Salazar Quispe")
                        .resultado("APROBADO")
                        .carbonoPct(0.21)
                        .manganesoPct(0.98)
                        .limiteFluenciaMpa(275.0)
                        .observacionesRnc("Certificado MTR POSCO conforme a norma ASTM A36.")
                        .fechaInspeccion(LocalDateTime.of(2026, 2, 22, 9, 30))
                        .build(),
                InspeccionQaQc.builder()
                        .lote(stk004)
                        .inspectorResponsable("Ing. Roberto Salazar Quispe")
                        .resultado("APROBADO")
                        .carbonoPct(0.20)
                        .manganesoPct(1.04)
                        .limiteFluenciaMpa(280.0)
                        .observacionesRnc("Ultrasonido y certificado de colada HT-81290 aprobados.")
                        .fechaInspeccion(LocalDateTime.of(2026, 2, 22, 14, 10))
                        .build(),
                InspeccionQaQc.builder()
                        .lote(stk005)
                        .inspectorResponsable("Ing. Roberto Salazar Quispe")
                        .resultado("APROBADO")
                        .carbonoPct(0.17)
                        .manganesoPct(1.10)
                        .limiteFluenciaMpa(290.0)
                        .observacionesRnc("MTR ArcelorMittal verificado sin observaciones.")
                        .fechaInspeccion(LocalDateTime.of(2026, 3, 5, 10, 0))
                        .build(),
                InspeccionQaQc.builder()
                        .lote(stk006)
                        .inspectorResponsable("Ing. Roberto Salazar Quispe")
                        .resultado("APROBADO")
                        .carbonoPct(0.18)
                        .manganesoPct(1.28)
                        .limiteFluenciaMpa(382.0)
                        .observacionesRnc("Ensayo de tracción y composición química aprobados.")
                        .fechaInspeccion(LocalDateTime.of(2026, 3, 6, 16, 30))
                        .build()
        ));

        // 7. 3 Retazos Útiles Iniciales y Registros de Corte coherentes
        retazoUtilRepository.saveAll(Arrays.asList(
                RetazoUtil.builder()
                        .codigoHijo("RET-STK002-1")
                        .lotePadre(stk002)
                        .coladaOriginal(stk002.getColadaHeatNumber())
                        .tipoPerfil(stk002.getTipoPerfil())
                        .normaAstm(stk002.getNormaAstm())
                        .longitudRemanenteM(3.20)
                        .pesoEstimadoKg(1240.0)
                        .estado(EstadoRetazo.DISPONIBLE)
                        .otAsignada(null)
                        .fechaGeneracion(LocalDateTime.of(2026, 3, 7, 11, 15))
                        .build(),
                RetazoUtil.builder()
                        .codigoHijo("RET-STK004-1")
                        .lotePadre(stk004)
                        .coladaOriginal(stk004.getColadaHeatNumber())
                        .tipoPerfil(stk004.getTipoPerfil())
                        .normaAstm(stk004.getNormaAstm())
                        .longitudRemanenteM(2.60)
                        .pesoEstimadoKg(1420.0)
                        .estado(EstadoRetazo.DISPONIBLE)
                        .otAsignada(null)
                        .fechaGeneracion(LocalDateTime.of(2026, 3, 9, 14, 50))
                        .build(),
                RetazoUtil.builder()
                        .codigoHijo("RET-STK005-1")
                        .lotePadre(stk005)
                        .coladaOriginal(stk005.getColadaHeatNumber())
                        .tipoPerfil(stk005.getTipoPerfil())
                        .normaAstm(stk005.getNormaAstm())
                        .longitudRemanenteM(2.10)
                        .pesoEstimadoKg(680.0)
                        .estado(EstadoRetazo.ASIGNADO)
                        .otAsignada(ot0118)
                        .fechaGeneracion(LocalDateTime.of(2026, 3, 10, 16, 20))
                        .build()
        ));

        registroCorteRepository.saveAll(Arrays.asList(
                RegistroCorte.builder()
                        .loteOrigen(stk002)
                        .otDestino(ot0045)
                        .longitudRequeridaM(8.80)
                        .sobranteM(3.20)
                        .tipoSobrante(TipoSobrante.RETAZO_UTIL)
                        .scrapGeneradoKg(0.0)
                        .ejecutadoPor("almacen")
                        .fechaCorte(LocalDateTime.of(2026, 3, 7, 11, 15))
                        .build(),
                RegistroCorte.builder()
                        .loteOrigen(stk004)
                        .otDestino(ot0102)
                        .longitudRequeridaM(9.40)
                        .sobranteM(2.60)
                        .tipoSobrante(TipoSobrante.RETAZO_UTIL)
                        .scrapGeneradoKg(0.0)
                        .ejecutadoPor("almacen")
                        .fechaCorte(LocalDateTime.of(2026, 3, 9, 14, 50))
                        .build(),
                RegistroCorte.builder()
                        .loteOrigen(stk001)
                        .otDestino(ot0045)
                        .longitudRequeridaM(11.10)
                        .sobranteM(0.90)
                        .tipoSobrante(TipoSobrante.SCRAP)
                        .scrapGeneradoKg(348.50)
                        .ejecutadoPor("almacen")
                        .fechaCorte(LocalDateTime.of(2026, 3, 11, 9, 40))
                        .build()
        ));

        // 8. Despacho Inicial coherente (VAL-2026-001)
        Despacho despacho1 = Despacho.builder()
                .codigoVale("VAL-2026-001")
                .ordenTrabajo(ot0045)
                .supervisorResponsable("Téc. Jorge Huamán Chávez")
                .pesoTotalKg(8000.0)
                .observaciones("Despacho prioritario de vigas estructurales y planchas hacia frente de armado Parque Eólico Punta Lomitas.")
                .fechaDespacho(LocalDateTime.of(2026, 3, 12, 10, 30))
                .build();

        DetalleDespacho det1 = DetalleDespacho.builder()
                .despacho(despacho1)
                .lote(stk002)
                .longitudRetiradaM(3.5)
                .pesoRetiradoKg(3500.0)
                .build();

        DetalleDespacho det2 = DetalleDespacho.builder()
                .despacho(despacho1)
                .lote(stk004)
                .longitudRetiradaM(3.0)
                .pesoRetiradoKg(4500.0)
                .build();

        despacho1.setDetalles(List.of(det1, det2));
        despachoRepository.save(despacho1);

        // 9. Bitácora Inicial de Auditoría (Top 5+ eventos 2026)
        auditoriaLogRepository.saveAll(Arrays.asList(
                AuditoriaLog.builder()
                        .usuario("logistica")
                        .modulo("IMPORTACIONES")
                        .accion("ARRIBO_PUERTO_CALLAO")
                        .detalle("Embarque IMP-004 (Baosteel Group - 54.0 T) en gestión de desaduanaje DUA 118-2026-10-031209.")
                        .fechaHora(LocalDateTime.of(2026, 3, 10, 9, 15))
                        .build(),
                AuditoriaLog.builder()
                        .usuario("qaqc")
                        .modulo("QA/QC")
                        .accion("VALIDACION_MTR_LIBERADO")
                        .detalle("Lote STK-006 (Colada HT-82410, Columna HSS) LIBERADO tras validación de certificado MTR.")
                        .fechaHora(LocalDateTime.of(2026, 3, 11, 11, 40))
                        .build(),
                AuditoriaLog.builder()
                        .usuario("almacen")
                        .modulo("CORTES / RETAZOS")
                        .accion("EJECUCION_CORTE_RETAZO_UTIL")
                        .detalle("Corte en lote STK-004 generó retazo útil RET-STK004-1 (2.60 m) heredando colada HT-81290.")
                        .fechaHora(LocalDateTime.of(2026, 3, 11, 16, 0))
                        .build(),
                AuditoriaLog.builder()
                        .usuario("almacen")
                        .modulo("DESPACHOS")
                        .accion("EMISION_VALE_SALIDA")
                        .detalle("Vale VAL-2026-001 emitido para OT-0045 (Parque Eólico Punta Lomitas) por 8,000.00 kg.")
                        .fechaHora(LocalDateTime.of(2026, 3, 12, 10, 30))
                        .build(),
                AuditoriaLog.builder()
                        .usuario("admin")
                        .modulo("CONFIGURACION")
                        .accion("INICIALIZACION_SISTEMA_2026")
                        .detalle("Parámetros operativos de Echeverría Izquierdo S.A. - Patio Principal Lima inicializados.")
                        .fechaHora(LocalDateTime.of(2026, 3, 15, 8, 0))
                        .build()
        ));
    }
}
