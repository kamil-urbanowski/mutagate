package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.objenesis.ObjenesisStd;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

class JwtAuthenticationFilterMutaGate3Test {

    static class StubJwtService extends JwtService {
        StubJwtService() {
            super(null);
        }

        @Override
        public String extractUsername(String token) {
            return "alice";
        }
    }

    static class StubUserDetailsService extends CustomUserDetailsService {
        StubUserDetailsService() {
            super(null);
        }

        @Override
        public UserDetails loadUserByUsername(String username) {
            return new User(username, "pw", List.of(new SimpleGrantedAuthority("ROLE_USER")));
        }
    }

    @Test
    void validBearerTokenWithEmptyContextAuthenticatesUser() throws Exception {
        SecurityContextHolder.clearContext();
        try {
            ObjenesisStd objenesis = new ObjenesisStd();
            JwtService jwtService = objenesis.newInstance(StubJwtService.class);
            CustomUserDetailsService uds = objenesis.newInstance(StubUserDetailsService.class);
            JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, uds);

            MockHttpServletRequest request = new MockHttpServletRequest();
            request.addHeader("Authorization", "Bearer some.jwt.token");
            MockHttpServletResponse response = new MockHttpServletResponse();
            MockFilterChain chain = new MockFilterChain();

            filter.doFilter(request, response, chain);

            assertNotNull(SecurityContextHolder.getContext().getAuthentication());
            assertEquals("alice", SecurityContextHolder.getContext().getAuthentication().getName());
            assertNotNull(chain.getRequest());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
