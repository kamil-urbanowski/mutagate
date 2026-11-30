package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

class JwtAuthenticationFilterMutaGate1Test {

    @Test
    void validBearerHeaderWithEmptyContextAuthenticatesAndContinuesChain() throws Exception {
        SecurityContextHolder.clearContext();
        try {
            JwtService jwtService = mock(JwtService.class);
            CustomUserDetailsService userDetailsService = mock(CustomUserDetailsService.class);
            UserDetails user = new User("alice", "pw", List.of(new SimpleGrantedAuthority("ROLE_DOCTOR")));
            when(jwtService.extractUsername("good-token")).thenReturn("alice");
            when(userDetailsService.loadUserByUsername("alice")).thenReturn(user);

            JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, userDetailsService);

            MockHttpServletRequest request = new MockHttpServletRequest();
            request.addHeader("Authorization", "Bearer good-token");
            MockHttpServletResponse response = new MockHttpServletResponse();
            MockFilterChain chain = new MockFilterChain();

            filter.doFilter(request, response, chain);

            assertNotNull(SecurityContextHolder.getContext().getAuthentication());
            assertSame(user, SecurityContextHolder.getContext().getAuthentication().getPrincipal());
            assertEquals(
                    "ROLE_DOCTOR",
                    SecurityContextHolder.getContext().getAuthentication()
                            .getAuthorities().iterator().next().getAuthority());
            assertNotNull(chain.getRequest());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
