package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextImpl;

class JwtAuthenticationFilterMutaGate6Test {

    @Test
    void invalidTokenClearsSecurityContextAndContinuesChain() throws Exception {
        JwtService jwtService = mock(JwtService.class);
        CustomUserDetailsService userDetailsService = mock(CustomUserDetailsService.class);
        when(jwtService.extractUsername("bad-token")).thenThrow(new JwtException("invalid"));

        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, userDetailsService);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer bad-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        SecurityContext original = new SecurityContextImpl();
        try {
            SecurityContextHolder.setContext(original);

            filter.doFilter(request, response, chain);

            SecurityContext after = SecurityContextHolder.getContext();
            assertNotNull(after);
            assertNull(after.getAuthentication());
            // clearContext() discards the held context, so a fresh one is created on access
            assertNotSame(original, after);
            assertSame(request, chain.getRequest());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
