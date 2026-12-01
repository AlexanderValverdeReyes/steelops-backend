package com.echeverria.steelops.service;

import com.echeverria.steelops.dto.request.EjecutarCorteRequestDTO;
import com.echeverria.steelops.dto.response.RegistroCorteResponseDTO;
import com.echeverria.steelops.exception.BusinessRuleException;
import com.echeverria.steelops.model.*;
import com.echeverria.steelops.model.enums.EstadoQa;
import com.echeverria.steelops.model.enums.EstadoRetazo;
import com.echeverria.steelops.model.enums.TipoSobrante;
import com.echeverria.steelops.repository.*;
import com.echeverria.steelops.service.impl.CorteServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("null")
class CorteServiceTest {

    @Mock
    private LoteInventarioRepository loteInventarioRepository;

    @Mock
    private OrdenTrabajoRepository ordenTrabajoRepository;

    @Mock
    private RetazoUtilRepository retazoUtilRepository;

    @Mock
    private RegistroCorteRepository registroCorteRepository;

    @Mock
    private ParametroSistemaRepository parametroSistemaRepository;

    @Mock
    private AuditoriaLogRepository auditoriaLogRepository;

    @InjectMocks
    private CorteServiceImpl corteService;

    @Test
    @DisplayName("TDD 1: Corte con sobrante > 1.50 m genera RetazoUtil heredando exactamente la colada del lote padre")
    void ejecutarCorte_ConSobranteMayorAUmbral_DebeGenerarRetazoUtilHeredandoColada() {
        // Arrange: Lote de 12.0 m y 12,000 kg -> Corte de 8.50 m deja sobrante de 3.50 m (> 1.50 m)
        LoteInventario loteLiberado = LoteInventario.builder()
                .id(1L)
                .codigoLote("STK-001")
                .tipoPerfil("Viga W12x26")
                .normaAstm("ASTM A572 Gr.50")
                .coladaHeatNumber("HT-77812")
                .longitudInicialM(12.0)
                .longitudDisponibleM(12.0)
                .pesoInicialKg(12000.0)
                .pesoDisponibleKg(12000.0)
                .ubicacionPatio("Bahía A")
                .estadoQa(EstadoQa.LIBERADO)
                .mtrAdjunto(true)
                .build();

        OrdenTrabajo otDestino = OrdenTrabajo.builder()
                .id(10L)
                .codigoOt("OT-0045")
                .nombreProyecto("Parque Eólico Punta Lomitas")
                .cliente("ENGIE Energía Perú S.A.")
                .estado("ACTIVA")
                .build();

        EjecutarCorteRequestDTO request = EjecutarCorteRequestDTO.builder()
                .loteId(1L)
                .otDestinoId(10L)
                .longitudRequeridaM(8.50)
                .ejecutadoPor("almacen")
                .build();

        when(loteInventarioRepository.findById(1L)).thenReturn(Optional.of(loteLiberado));
        when(ordenTrabajoRepository.findById(10L)).thenReturn(Optional.of(otDestino));
        when(parametroSistemaRepository.findById("longitud_min_retazo"))
                .thenReturn(Optional.of(new ParametroSistema("longitud_min_retazo", "1.50", "Umbral retazo")));
        when(retazoUtilRepository.countByLotePadreId(1L)).thenReturn(0L);
        when(retazoUtilRepository.save(any(RetazoUtil.class))).thenAnswer(inv -> inv.getArgument(0));
        when(loteInventarioRepository.save(any(LoteInventario.class))).thenAnswer(inv -> inv.getArgument(0));
        when(registroCorteRepository.save(any(RegistroCorte.class))).thenAnswer(inv -> inv.getArgument(0));
        when(auditoriaLogRepository.save(any(AuditoriaLog.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        RegistroCorteResponseDTO response = corteService.ejecutarCorte(request);

        // Assert
        assertNotNull(response);
        assertEquals(TipoSobrante.RETAZO_UTIL, response.getTipoSobrante());
        assertEquals(3.50, response.getSobranteM());
        assertEquals(0.0, response.getScrapGeneradoKg());
        assertNotNull(response.getRetazoGenerado());
        assertEquals("HT-77812", response.getRetazoGenerado().getColadaOriginal());
        assertEquals("RET-STK001-1", response.getRetazoGenerado().getCodigoHijo());
        assertEquals(EstadoRetazo.DISPONIBLE, response.getRetazoGenerado().getEstado());
        assertEquals(3500.0, response.getRetazoGenerado().getPesoEstimadoKg());

        verify(retazoUtilRepository, times(1)).save(any(RetazoUtil.class));
        assertEquals(0.0, loteLiberado.getLongitudDisponibleM());
    }

    @Test
    @DisplayName("TDD 2: Corte con sobrante <= 1.50 m no crea retazo útil y acumula el peso del sobrante como Scrap")
    void ejecutarCorte_ConSobranteMenorOIgualAUmbral_DebeAcumularScrap() {
        // Arrange: Lote de 12.0 m y 12,000 kg -> Corte de 11.00 m deja sobrante de 1.00 m (<= 1.50 m)
        LoteInventario loteLiberado = LoteInventario.builder()
                .id(2L)
                .codigoLote("STK-003")
                .tipoPerfil("Plancha 12mm")
                .normaAstm("ASTM A36")
                .coladaHeatNumber("HT-81234")
                .longitudInicialM(12.0)
                .longitudDisponibleM(12.0)
                .pesoInicialKg(12000.0)
                .pesoDisponibleKg(12000.0)
                .ubicacionPatio("Bahía B")
                .estadoQa(EstadoQa.LIBERADO)
                .mtrAdjunto(true)
                .build();

        OrdenTrabajo otDestino = OrdenTrabajo.builder()
                .id(11L)
                .codigoOt("OT-0102")
                .nombreProyecto("Puente Grúa Nave B")
                .estado("EN_FABRICACION")
                .build();

        EjecutarCorteRequestDTO request = EjecutarCorteRequestDTO.builder()
                .loteId(2L)
                .otDestinoId(11L)
                .longitudRequeridaM(11.00)
                .ejecutadoPor("almacen")
                .build();

        when(loteInventarioRepository.findById(2L)).thenReturn(Optional.of(loteLiberado));
        when(ordenTrabajoRepository.findById(11L)).thenReturn(Optional.of(otDestino));
        when(parametroSistemaRepository.findById("longitud_min_retazo"))
                .thenReturn(Optional.of(new ParametroSistema("longitud_min_retazo", "1.50", "Umbral retazo")));
        when(loteInventarioRepository.save(any(LoteInventario.class))).thenAnswer(inv -> inv.getArgument(0));
        when(registroCorteRepository.save(any(RegistroCorte.class))).thenAnswer(inv -> inv.getArgument(0));
        when(auditoriaLogRepository.save(any(AuditoriaLog.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        RegistroCorteResponseDTO response = corteService.ejecutarCorte(request);

        // Assert
        assertNotNull(response);
        assertEquals(TipoSobrante.SCRAP, response.getTipoSobrante());
        assertEquals(1.00, response.getSobranteM());
        assertEquals(1000.0, response.getScrapGeneradoKg());
        assertNull(response.getRetazoGenerado());
        verify(retazoUtilRepository, never()).save(any(RetazoUtil.class));
    }

    @Test
    @DisplayName("TDD 3: Intentar ejecutar corte sobre un lote en CUARENTENA lanza BusinessRuleException")
    void ejecutarCorte_SobreLoteEnCuarentena_DebeLanzarBusinessRuleException() {
        // Arrange
        LoteInventario loteCuarentena = LoteInventario.builder()
                .id(7L)
                .codigoLote("STK-007")
                .tipoPerfil("Viga IPE 200")
                .coladaHeatNumber("HT-83901")
                .longitudDisponibleM(12.0)
                .pesoDisponibleKg(9600.0)
                .estadoQa(EstadoQa.CUARENTENA)
                .mtrAdjunto(false)
                .build();

        EjecutarCorteRequestDTO request = EjecutarCorteRequestDTO.builder()
                .loteId(7L)
                .otDestinoId(10L)
                .longitudRequeridaM(6.0)
                .ejecutadoPor("almacen")
                .build();

        when(loteInventarioRepository.findById(7L)).thenReturn(Optional.of(loteCuarentena));

        // Act & Assert
        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> corteService.ejecutarCorte(request));
        assertTrue(ex.getMessage().contains("CUARENTENA"));
        verify(registroCorteRepository, never()).save(any());
        verify(retazoUtilRepository, never()).save(any());
    }
}
