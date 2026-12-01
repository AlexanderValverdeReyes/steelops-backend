package com.echeverria.steelops;

import com.echeverria.steelops.dto.request.LoginRequestDTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@SuppressWarnings("null")
class SteelopsBackendApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Integración E2E: Login JWT, Dashboard JPQL, Inventario CSV, Reportes y Configuración")
    void flujoCompletoAutenticacionYEndpointsOperativos() throws Exception {
        // 1. Login con usuario admin y obtención de JWT
        LoginRequestDTO loginRequest = LoginRequestDTO.builder()
                .username("admin")
                .password("Password123!")
                .build();

        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.username", is("admin")))
                .andExpect(jsonPath("$.rol", is("ROLE_ADMIN")))
                .andReturn();

        JsonNode jsonNode = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        String jwtToken = jsonNode.get("token").asText();
        String bearer = "Bearer " + jwtToken;

        // 2. Endpoint /api/v1/auth/me
        mockMvc.perform(get("/api/v1/auth/me").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is("admin")));

        // 3. Módulo 1: Dashboard Resumen con consultas JPQL y Alertas Reactivas
        mockMvc.perform(get("/api/v1/dashboard/resumen").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tonelajeTransito", is(65.0)))
                .andExpect(jsonPath("$.stockLiberadoKg", greaterThan(0.0)))
                .andExpect(jsonPath("$.alertasReactivas", not(empty())))
                .andExpect(jsonPath("$.ultimosMovimientos", hasSize(5)));

        // 4. Módulo 2: Importaciones y Expediente Documental
        mockMvc.perform(get("/api/v1/importaciones").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)));

        mockMvc.perform(get("/api/v1/importaciones/1/expediente").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigoImp", is("IMP-001")))
                .andExpect(jsonPath("$.checklistDocumental", not(empty())));

        // 5. Módulo 3: QA/QC filtro por estado
        mockMvc.perform(get("/api/v1/qa-qc?estado=CUARENTENA").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // 6. Módulo 4: Inventario y Exportación CSV
        mockMvc.perform(get("/api/v1/inventario/exportar-csv").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=inventario_steelops.csv"));

        // 7. Módulo 5: Retazos y Scrap Acumulado
        mockMvc.perform(get("/api/v1/cortes/scrap-acumulado").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalScrapAcumuladoKg", is(348.50)));

        // 8. Módulo 6: Órdenes de Trabajo y Despachos
        mockMvc.perform(get("/api/v1/ordenes-trabajo").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));

        // 9. Módulo 7: Reportes Métricas y Auditoría
        mockMvc.perform(get("/api/v1/reportes/metricas").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.porcentajeEficiencia", greaterThan(0.0)));

        // 10. Módulo 8: Configuración
        mockMvc.perform(get("/api/v1/configuracion").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.empresaNombre", is("Echeverría Izquierdo S.A.")));
    }
}
