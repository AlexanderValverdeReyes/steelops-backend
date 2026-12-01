package com.echeverria.steelops.service;

import com.echeverria.steelops.dto.request.RechazarRncRequestDTO;
import com.echeverria.steelops.dto.request.ValidarMtrRequestDTO;
import com.echeverria.steelops.dto.response.InspeccionQaQcResponseDTO;
import com.echeverria.steelops.exception.BusinessRuleException;
import com.echeverria.steelops.model.AuditoriaLog;
import com.echeverria.steelops.model.InspeccionQaQc;
import com.echeverria.steelops.model.LoteInventario;
import com.echeverria.steelops.model.enums.EstadoQa;
import com.echeverria.steelops.repository.AuditoriaLogRepository;
import com.echeverria.steelops.repository.InspeccionQaQcRepository;
import com.echeverria.steelops.repository.LoteInventarioRepository;
import com.echeverria.steelops.service.impl.QaQcServiceImpl;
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
class QaQcServiceTest {

    @Mock
    private LoteInventarioRepository loteInventarioRepository;

    @Mock
    private InspeccionQaQcRepository inspeccionQaQcRepository;

    @Mock
    private AuditoriaLogRepository auditoriaLogRepository;

    @InjectMocks
    private QaQcServiceImpl qaQcService;

    @Test
    @DisplayName("TDD 1: Aprobación de MTR cambia lote a LIBERADO y marca mtrAdjunto = true")
    void validarMtr_EnLoteCuarentena_DebeLiberarLoteYAdjuntarMtr() {
        // Arrange
        LoteInventario loteCuarentena = LoteInventario.builder()
                .id(7L)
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
                .build();

        ValidarMtrRequestDTO request = ValidarMtrRequestDTO.builder()
                .inspectorResponsable("Ing. Roberto Salazar Quispe")
                .carbonoPct(0.19)
                .manganesoPct(1.15)
                .limiteFluenciaMpa(285.0)
                .observaciones("Certificado MTR verificado sin desviaciones.")
                .build();

        when(loteInventarioRepository.findById(7L)).thenReturn(Optional.of(loteCuarentena));
        when(loteInventarioRepository.save(any(LoteInventario.class))).thenAnswer(inv -> inv.getArgument(0));
        when(inspeccionQaQcRepository.findByLoteId(7L)).thenReturn(Optional.empty());
        when(inspeccionQaQcRepository.save(any(InspeccionQaQc.class))).thenAnswer(inv -> inv.getArgument(0));
        when(auditoriaLogRepository.save(any(AuditoriaLog.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        InspeccionQaQcResponseDTO response = qaQcService.validarMtr(7L, request);

        // Assert
        assertNotNull(response);
        assertEquals(EstadoQa.LIBERADO, response.getEstadoQa());
        assertTrue(response.getMtrAdjunto());
        assertEquals("APROBADO", response.getResultado());
        assertEquals(0.19, response.getCarbonoPct());
        assertEquals(285.0, response.getLimiteFluenciaMpa());
        verify(loteInventarioRepository, times(1)).save(loteCuarentena);
        verify(inspeccionQaQcRepository, times(1)).save(any(InspeccionQaQc.class));
    }

    @Test
    @DisplayName("TDD 2: Rechazo RNC marca el lote como RECHAZADO y guarda observaciones RNC")
    void rechazarRnc_ConMotivoValido_DebeMarcarLoteRechazado() {
        // Arrange
        LoteInventario loteCuarentena = LoteInventario.builder()
                .id(8L)
                .codigoLote("STK-008")
                .tipoPerfil("Columna HSS")
                .normaAstm("ASTM A572 Gr.50")
                .coladaHeatNumber("HT-84512")
                .estadoQa(EstadoQa.CUARENTENA)
                .mtrAdjunto(false)
                .build();

        RechazarRncRequestDTO request = RechazarRncRequestDTO.builder()
                .inspectorResponsable("Ing. Roberto Salazar Quispe")
                .observacionesRnc("Porcentaje de carbono (0.34%) excede límite máximo permitido por norma ASTM A572.")
                .carbonoPct(0.34)
                .manganesoPct(1.40)
                .limiteFluenciaMpa(310.0)
                .build();

        when(loteInventarioRepository.findById(8L)).thenReturn(Optional.of(loteCuarentena));
        when(loteInventarioRepository.save(any(LoteInventario.class))).thenAnswer(inv -> inv.getArgument(0));
        when(inspeccionQaQcRepository.findByLoteId(8L)).thenReturn(Optional.empty());
        when(inspeccionQaQcRepository.save(any(InspeccionQaQc.class))).thenAnswer(inv -> inv.getArgument(0));
        when(auditoriaLogRepository.save(any(AuditoriaLog.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        InspeccionQaQcResponseDTO response = qaQcService.rechazarRnc(8L, request);

        // Assert
        assertNotNull(response);
        assertEquals(EstadoQa.RECHAZADO, response.getEstadoQa());
        assertFalse(response.getMtrAdjunto());
        assertEquals("RECHAZADO", response.getResultado());
        assertTrue(response.getObservacionesRnc().contains("excede límite"));
    }

    @Test
    @DisplayName("TDD 3: Rechazo RNC sin motivo obligatorio lanza BusinessRuleException")
    void rechazarRnc_SinMotivo_DebeLanzarBusinessRuleException() {
        RechazarRncRequestDTO request = RechazarRncRequestDTO.builder()
                .inspectorResponsable("Ing. Roberto Salazar Quispe")
                .observacionesRnc("   ")
                .build();

        assertThrows(BusinessRuleException.class, () -> qaQcService.rechazarRnc(8L, request));
        verify(loteInventarioRepository, never()).save(any());
    }
}
