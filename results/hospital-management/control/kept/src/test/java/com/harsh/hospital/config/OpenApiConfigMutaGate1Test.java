package com.harsh.hospital.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import java.util.List;
import org.junit.jupiter.api.Test;

class OpenApiConfigMutaGate1Test {

    @Test
    void hospitalOpenApiDefinesInfoAndBearerJwtSecurity() {
        OpenAPI api = new OpenApiConfig().hospitalOpenApi();

        assertNotNull(api);
        assertNotNull(api.getInfo());
        assertEquals("Hospital Management API", api.getInfo().getTitle());
        assertEquals("0.1.0", api.getInfo().getVersion());
        assertEquals(
                "REST API for patients, doctors, appointments and records.",
                api.getInfo().getDescription());

        List<SecurityRequirement> requirements = api.getSecurity();
        assertNotNull(requirements);
        assertEquals(1, requirements.size());
        assertTrue(requirements.get(0).containsKey("bearerAuth"));
        assertEquals(1, requirements.get(0).size());
        assertEquals(List.of(), requirements.get(0).get("bearerAuth"));

        assertNotNull(api.getComponents());
        assertNotNull(api.getComponents().getSecuritySchemes());
        assertEquals(1, api.getComponents().getSecuritySchemes().size());
        SecurityScheme scheme = api.getComponents().getSecuritySchemes().get("bearerAuth");
        assertNotNull(scheme);
        assertEquals(SecurityScheme.Type.HTTP, scheme.getType());
        assertEquals("bearer", scheme.getScheme());
        assertEquals("JWT", scheme.getBearerFormat());
    }
}
