package com.harsh.hospital.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.junit.jupiter.api.Test;

class OpenApiConfigMutaGate1Test {

    @Test
    void hospitalOpenApiBuildsExpectedDefinition() {
        OpenAPI api = new OpenApiConfig().hospitalOpenApi();

        assertNotNull(api);
        assertNotNull(api.getInfo());
        assertEquals("Hospital Management API", api.getInfo().getTitle());
        assertEquals("0.1.0", api.getInfo().getVersion());
        assertEquals(
                "REST API for patients, doctors, appointments and records.",
                api.getInfo().getDescription());

        assertNotNull(api.getSecurity());
        assertEquals(1, api.getSecurity().size());
        assertEquals(true, api.getSecurity().get(0).containsKey("bearerAuth"));

        assertNotNull(api.getComponents());
        SecurityScheme scheme = api.getComponents().getSecuritySchemes().get("bearerAuth");
        assertNotNull(scheme);
        assertEquals(SecurityScheme.Type.HTTP, scheme.getType());
        assertEquals("bearer", scheme.getScheme());
        assertEquals("JWT", scheme.getBearerFormat());
    }
}
