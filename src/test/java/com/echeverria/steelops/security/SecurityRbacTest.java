package com.echeverria.steelops.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@SuppressWarnings("null")
class SecurityRbacTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String CONFIG_UPDATE_JSON = """
            {
              "diasAlertaAduana": 3,
              "longitudMinRetazo": 1.50,
              "almacenActivo": "Patio Principal - Lima, Perú",
              "empresaNombre": "Echeverría Izquierdo S.A."
            }
            """;

    @Test
    @DisplayName("RBAC LOGISTICA: 200 en Importaciones/Dashboard/Inventario/Config GET y 403 estricto en QA/QC, Cortes, Despachos, Reportes y Config PUT")
    @WithMockUser(username = "logistica", roles = {"LOGISTICA"})
    void logisticaDebeTenerAccesoExclusivoASuFuncion() throws Exception {
        // Módulos permitidos (200 OK)
        mockMvc.perform(get("/api/v1/dashboard/resumen"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/inventario"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/importaciones"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/configuracion"))
                .andExpect(status().isOk());

        // Módulos prohibidos (403 Forbidden + JSON estructurado)
        mockMvc.perform(get("/api/v1/qa-qc"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("Acceso denegado: tu rol no tiene permisos para ejecutar esta operación."));

        mockMvc.perform(get("/api/v1/cortes/scrap-acumulado"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(get("/api/v1/despachos"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(get("/api/v1/reportes/metricas"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(put("/api/v1/configuracion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CONFIG_UPDATE_JSON))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @DisplayName("RBAC QA_QC: 200 en QA/QC/Dashboard/Inventario/Config GET y 403 estricto en Importaciones, Cortes, Despachos, Reportes y Config PUT")
    @WithMockUser(username = "qaqc", roles = {"QA_QC"})
    void qaqcDebeTenerAccesoExclusivoASuFuncion() throws Exception {
        // Módulos permitidos (200 OK)
        mockMvc.perform(get("/api/v1/dashboard/resumen"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/inventario"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/qa-qc"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/configuracion"))
                .andExpect(status().isOk());

        // Módulos prohibidos (403 Forbidden + JSON estructurado)
        mockMvc.perform(get("/api/v1/importaciones"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("Acceso denegado: tu rol no tiene permisos para ejecutar esta operación."));

        mockMvc.perform(get("/api/v1/cortes/scrap-acumulado"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(get("/api/v1/despachos"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(get("/api/v1/reportes/metricas"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(put("/api/v1/configuracion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CONFIG_UPDATE_JSON))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @DisplayName("RBAC ALMACEN: 200 en Retazos, Cortes y Despachos y 403 estricto en Importaciones, QA/QC, Reportes y Config PUT")
    @WithMockUser(username = "almacen", roles = {"ALMACEN"})
    void almacenDebeTenerAccesoExclusivoASuFuncion() throws Exception {
        // Módulos permitidos (200 OK)
        mockMvc.perform(get("/api/v1/dashboard/resumen"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/inventario"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/retazos"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/cortes/scrap-acumulado"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/despachos"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/configuracion"))
                .andExpect(status().isOk());

        // Módulos prohibidos (403 Forbidden + JSON estructurado)
        mockMvc.perform(get("/api/v1/importaciones"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("Acceso denegado: tu rol no tiene permisos para ejecutar esta operación."));

        mockMvc.perform(get("/api/v1/qa-qc"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(get("/api/v1/reportes/metricas"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(put("/api/v1/configuracion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CONFIG_UPDATE_JSON))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @DisplayName("RBAC ADMIN: 200 en todos los módulos operativos y administrativos")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void adminDebeTenerAccesoTotalATodosLosModulos() throws Exception {
        mockMvc.perform(get("/api/v1/dashboard/resumen"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/importaciones"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/qa-qc"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/inventario"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/retazos"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/cortes/scrap-acumulado"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/despachos"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/ordenes-trabajo"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/reportes/metricas"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/reportes/auditoria"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/configuracion"))
                .andExpect(status().isOk());
        mockMvc.perform(put("/api/v1/configuracion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CONFIG_UPDATE_JSON))
                .andExpect(status().isOk());
    }
}
