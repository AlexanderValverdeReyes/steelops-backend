package com.echeverria.steelops.service;

import com.echeverria.steelops.dto.response.ImportacionResponseDTO;
import com.echeverria.steelops.exception.BusinessRuleException;
import com.echeverria.steelops.model.AuditoriaLog;
import com.echeverria.steelops.model.Importacion;
import com.echeverria.steelops.model.LoteInventario;
import com.echeverria.steelops.model.enums.EstadoAduanero;
import com.echeverria.steelops.model.enums.EstadoQa;
import com.echeverria.steelops.repository.AuditoriaLogRepository;
import com.echeverria.steelops.repository.ImportacionRepository;
import com.echeverria.steelops.repository.LoteInventarioRepository;
import com.echeverria.steelops.repository.ParametroSistemaRepository;
import com.echeverria.steelops.service.impl.ImportacionServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("null")
class ImportacionServiceTest {

    @Mock
    private ImportacionRepository importacionRepository;

    @Mock
    private LoteInventarioRepository loteInventarioRepository;

    @Mock
    private AuditoriaLogRepository auditoriaLogRepository;

    @Mock
    private ParametroSistemaRepository parametroSistemaRepository;

    @InjectMocks
    private ImportacionServiceImpl importacionService;

    @Test
    @DisplayName("TDD 1: Avance de ADUANA_AGENTE a DESCARGA_PATIO crea automáticamente lote en CUARENTENA sin MTR")
    void avanzarEstado_HaciaDescargaPatio_DebeCrearLoteEnCuarentena() {
        // Arrange
        Importacion importacionEnAduana = Importacion.builder()
                .id(1L)
                .codigoImp("IMP-004")
                .proveedor("Baosteel Group")
                .paisOrigen("China")
                .tipoMaterial("Columna HSS 200x200x8")
                .normaAstm("ASTM A572 Gr.50")
                .toneladas(54.0)
                .estadoAduanero(EstadoAduanero.ADUANA_AGENTE)
                .diasEnPuerto(4)
                .dua("118-2026-10-031209")
                .bl("COSU-2026-9450")
                .incoterm("CIF")
                .fechaRegistro(LocalDateTime.now())
                .build();

        when(importacionRepository.findById(1L)).thenReturn(Optional.of(importacionEnAduana));
        when(importacionRepository.save(any(Importacion.class))).thenAnswer(inv -> inv.getArgument(0));
        when(loteInventarioRepository.count()).thenReturn(8L);
        when(loteInventarioRepository.save(any(LoteInventario.class))).thenAnswer(inv -> inv.getArgument(0));
        when(auditoriaLogRepository.save(any(AuditoriaLog.class))).thenAnswer(inv -> inv.getArgument(0));
        when(parametroSistemaRepository.findById("dias_alerta_aduana")).thenReturn(Optional.empty());

        // Act
        ImportacionResponseDTO response = importacionService.avanzarEstado(1L, "logistica");

        // Assert
        assertNotNull(response);
        assertEquals(EstadoAduanero.DESCARGA_PATIO, response.getEstadoAduanero());

        ArgumentCaptor<LoteInventario> loteCaptor = ArgumentCaptor.forClass(LoteInventario.class);
        verify(loteInventarioRepository, times(1)).save(loteCaptor.capture());

        LoteInventario loteCreado = loteCaptor.getValue();
        assertEquals(EstadoQa.CUARENTENA, loteCreado.getEstadoQa());
        assertFalse(loteCreado.getMtrAdjunto());
        assertEquals("STK-009", loteCreado.getCodigoLote());
        assertEquals(54000.0, loteCreado.getPesoInicialKg());
        assertEquals(54000.0, loteCreado.getPesoDisponibleKg());
        assertNotNull(loteCreado.getColadaHeatNumber());
        assertTrue(loteCreado.getColadaHeatNumber().startsWith("HT-"));
        verify(auditoriaLogRepository, times(1)).save(any(AuditoriaLog.class));
    }

    @Test
    @DisplayName("TDD 2: Intentar avanzar una importación en estado CONCLUIDO lanza BusinessRuleException")
    void avanzarEstado_CuandoYaEstaConcluido_DebeLanzarBusinessRuleException() {
        // Arrange
        Importacion importacionConcluida = Importacion.builder()
                .id(2L)
                .codigoImp("IMP-001")
                .estadoAduanero(EstadoAduanero.CONCLUIDO)
                .build();

        when(importacionRepository.findById(2L)).thenReturn(Optional.of(importacionConcluida));

        // Act & Assert
        assertThrows(BusinessRuleException.class, () -> importacionService.avanzarEstado(2L, "logistica"));
        verify(loteInventarioRepository, never()).save(any());
    }
}
