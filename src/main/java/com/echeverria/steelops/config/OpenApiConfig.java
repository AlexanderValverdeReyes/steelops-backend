package com.echeverria.steelops.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI steelOpsOpenAPI() {
        final String securitySchemeName = "bearerAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("SteelOps WMS - API RESTful Empresarial")
                        .version("1.0.0")
                        .description("Back-End Corporativo para Gestión de Importaciones, Recepción QA/QC, Inventario de Acero Estructural, Simulador de Corte/Retazos y Despachos a Obra - Echeverría Izquierdo S.A. (Lima, Perú - 2026)")
                        .contact(new Contact()
                                .name("Arquitectura de Software - Echeverría Izquierdo S.A.")
                                .email("arquitectura.ti@echeverriaizquierdo.pe")))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")));
    }
}
