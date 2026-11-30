package com.harsh.hospital.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class AuthDtosMutaGate1Test {

    @Test
    void bearerPopulatesAllFieldsAndFixesTokenTypeToBearer() {
        AuthDtos.AuthResponse response = AuthDtos.AuthResponse.bearer("jwt-token-123", "alice", "DOCTOR");

        assertEquals("jwt-token-123", response.token());
        assertEquals("Bearer", response.tokenType());
        assertEquals("alice", response.username());
        assertEquals("DOCTOR", response.role());

        AuthDtos.AuthResponse other = AuthDtos.AuthResponse.bearer("other-token", "bob", "PATIENT");
        assertNotSame(response, other);
        assertEquals("Bearer", other.tokenType());
        assertEquals("other-token", other.token());
        assertEquals("bob", other.username());
        assertEquals("PATIENT", other.role());

        AuthDtos.AuthResponse nulls = AuthDtos.AuthResponse.bearer(null, null, null);
        assertNull(nulls.token());
        assertEquals("Bearer", nulls.tokenType());
        assertNull(nulls.username());
        assertNull(nulls.role());

        assertEquals(new AuthDtos.AuthResponse("jwt-token-123", "Bearer", "alice", "DOCTOR"), response);
    }
}
