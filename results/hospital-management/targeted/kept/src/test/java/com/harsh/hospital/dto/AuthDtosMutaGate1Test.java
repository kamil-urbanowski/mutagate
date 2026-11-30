package com.harsh.hospital.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

class AuthDtosMutaGate1Test {

    @Test
    void bearerCreatesResponseWithBearerTokenType() {
        AuthDtos.AuthResponse response = AuthDtos.AuthResponse.bearer("abc.def.ghi", "alice", "ADMIN");

        assertNotNull(response);
        assertEquals("abc.def.ghi", response.token());
        assertEquals("Bearer", response.tokenType());
        assertEquals("alice", response.username());
        assertEquals("ADMIN", response.role());
    }
}
