package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

import com.harsh.hospital.config.JwtProperties;
import org.junit.jupiter.api.Test;

class JwtServiceMutaGate2Test {

    @Test
    void generateTokenReturnsNonEmptyTokenWithUsernameSubject() throws Exception {
        JwtProperties props = new JwtProperties(
                "0123456789abcdef0123456789abcdef0123456789abcdef", 60000L);
        JwtService service = new JwtService(props);

        Object roleValue = AppUserDetails.class.getMethod("getRole")
                .getReturnType().getEnumConstants()[0];

        AppUserDetails user = mock(AppUserDetails.class);
        doReturn("alice").when(user).getUsername();
        doReturn(roleValue).when(user).getRole();
        doReturn(7L).when(user).getUserId();

        String token = service.generateToken(user);

        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertEquals(3, token.split("\\.").length);
        assertEquals("alice", service.extractUsername(token));
    }
}
