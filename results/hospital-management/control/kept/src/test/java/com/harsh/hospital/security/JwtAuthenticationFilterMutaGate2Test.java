package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.objenesis.ObjenesisStd;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.authority.AuthorityUtils;

class JwtAuthenticationFilterMutaGate2Test {

    static class StubJwtService extends JwtService {
        String seenToken;

        StubJwtService() {
            super(null);
        }

        @Override
        public String extractUsername(String token) {
            seenToken = token;
            return "alice";
        }
    }

    static class StubUserDetailsService extends CustomUserDetailsService {
        String seenUsername;
        UserDetails result;

        StubUserDetailsService() {
            super(null);
        }

        @Override
        public UserDetails loadUserByUsername(String username) {
            seenUsername = username;
            return result;
        }
    }

    @Test
    void constructorStoresCollaboratorsAndFilterUsesThem() throws Exception {
        ObjenesisStd objenesis = new ObjenesisStd();
        StubJwtService jwt = objenesis.newInstance(StubJwtService.class);
        StubUserDetailsService users = objenesis.newInstance(StubUserDetailsService.class);
        UserDetails user = new User("alice", "pw", AuthorityUtils.createAuthorityList("ROLE_DOCTOR"));
        users.result = user;

        SecurityContextHolder.clearContext();
        try {
            JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwt, users);

            MockHttpServletRequest request = new MockHttpServletRequest();
            request.addHeader("Authorization", "Bearer my.token.value");
            MockHttpServletResponse response = new MockHttpServletResponse();
            MockFilterChain chain = new MockFilterChain();

            filter.doFilter(request, response, chain);

            assertEquals("my.token.value", jwt.seenToken);
            assertEquals("alice", users.seenUsername);
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            assertNotNull(auth);
            assertSame(user, auth.getPrincipal());
            assertEquals(1, auth.getAuthorities().size());
            assertEquals("ROLE_DOCTOR", auth.getAuthorities().iterator().next().getAuthority());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
