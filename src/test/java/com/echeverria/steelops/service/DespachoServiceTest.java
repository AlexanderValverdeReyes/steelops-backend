package com.echeverria.steelops.service;

import com.echeverria.steelops.dto.request.DespachoRequestDTO;
import com.echeverria.steelops.dto.request.ItemDespachoRequestDTO;
import com.echeverria.steelops.dto.response.DespachoResponseDTO;
import com.echeverria.steelops.exception.BusinessRuleException;
import com.echeverria.steelops.model.AuditoriaLog;
import com.echeverria.steelops.model.Despacho;
import com.echeverria.steelops.model.LoteInventario;
import com.echeverria.steelops.model.OrdenTrabajo;
import com.echeverria.steelops.model.enums.EstadoQa;
import com.echeverria.steelops.repository.AuditoriaLogRepository;
import com.echeverria.steelops.repository.DespachoRepository;
import com.echeverria.steelops.repository.LoteInventarioRepository;
import com.echeverria.steelops.repository.OrdenTrabajoRepository;
import com.echeverria.steelops.service.impl.DespachoServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("null")
class DespachoServiceTest {

    @Mock
    private DespachoRepository despachoRepository;

    @Mock
    private OrdenTrabajoRepository ordenTrabajoRepository;

    @Mock
    private LoteInventarioRepository loteInventarioRepository;

    @Mock
    private AuditoriaLogRepository auditoriaLogRepository;

    @InjectMocks
    private DespachoServiceImpl despachoService;

    @Test
    @DisplayName("TDD 1: Despacho válido descuenta stock del lote LIBERADO y genera vale VAL-2026-XXX")
    void crearDespacho_ConStockSuficiente_DebeDescontarStockYGenerarVale() {
        // Arrange
        OrdenTrabajo ot = OrdenTrabajo.builder()
                .id(1L)
                .codigoOt("OT-0045")
                .nombreProyecto("Parque Eólico Punta Lomitas")
                .cliente("ENGIE Energía Perú S.A.")
                .estado("ACTIVA")
                .build();

        LoteInventario loteLiberado = LoteInventario.builder()
                .id(3L)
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
                .build();

        ItemDespachoRequestDTO item = ItemDespachoRequestDTO.builder()
                .loteId(3L)
                .longitudRetiradaM(4.0)
                .pesoRetiradoKg(6000.0)
                .build();

        DespachoRequestDTO request = DespachoRequestDTO.builder()
                .ordenTrabajoId(1L)
                .supervisorResponsable("Téc. Jorge Huamán Chávez")
                .observaciones("Despacho a taller de armado")
                .items(List.of(item))
                .build();

        when(ordenTrabajoRepository.findById(1L)).thenReturn(Optional.of(ot));
        when(despachoRepository.count()).thenReturn(1L);
        when(loteInventarioRepository.findById(3L)).thenReturn(Optional.of(loteLiberado));
        when(loteInventarioRepository.save(any(LoteInventario.class))).thenAnswer(inv -> inv.getArgument(0));
        when(despachoRepository.save(any(Despacho.class))).thenAnswer(inv -> inv.getArgument(0));
        when(auditoriaLogRepository.save(any(AuditoriaLog.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        DespachoResponseDTO response = despachoService.crearDespacho(request);

        // Assert
        assertNotNull(response);
        assertEquals("VAL-2026-002", response.getCodigoVale());
        assertEquals(6000.0, response.getPesoTotalKg());
        assertEquals(8.0, loteLiberado.getLongitudDisponibleM());
        assertEquals(12000.0, loteLiberado.getPesoDisponibleKg());
        verify(loteInventarioRepository, times(1)).save(loteLiberado);
        verify(despachoRepository, times(1)).save(any(Despacho.class));
    }

    @Test
    @DisplayName("TDD 2: Despacho con longitud solicitada mayor al stock disponible lanza BusinessRuleException")
    void crearDespacho_ConStockInsuficiente_DebeLanzarBusinessRuleException() {
        // Arrange
        OrdenTrabajo ot = OrdenTrabajo.builder()
                .id(1L)
                .codigoOt("OT-0045")
                .nombreProyecto("Parque Eólico Punta Lomitas")
                .build();

        LoteInventario loteConPocoStock = LoteInventario.builder()
                .id(2L)
                .codigoLote("STK-002")
                .tipoPerfil("Viga W12x26")
                .coladaHeatNumber("HT-77819")
                .longitudDisponibleM(3.0)
                .pesoDisponibleKg(3000.0)
                .estadoQa(EstadoQa.LIBERADO)
                .mtrAdjunto(true)
                .build();

        ItemDespachoRequestDTO itemExcesivo = ItemDespachoRequestDTO.builder()
                .loteId(2L)
                .longitudRetiradaM(8.0) // Mayor a 3.0 m disponibles
                .build();

        DespachoRequestDTO request = DespachoRequestDTO.builder()
                .ordenTrabajoId(1L)
                .supervisorResponsable("Téc. Jorge Huamán Chávez")
                .items(List.of(itemExcesivo))
                .build();

        when(ordenTrabajoRepository.findById(1L)).thenReturn(Optional.of(ot));
        when(despachoRepository.count()).thenReturn(1L);
        when(loteInventarioRepository.findById(2L)).thenReturn(Optional.of(loteConPocoStock));

        // Act & Assert
        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> despachoService.crearDespacho(request));
        assertTrue(ex.getMessage().contains("Stock insuficiente"));
        verify(despachoRepository, never()).save(any());
    }
}
