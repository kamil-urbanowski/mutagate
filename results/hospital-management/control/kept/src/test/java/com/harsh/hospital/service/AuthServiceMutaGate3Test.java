package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import com.harsh.hospital.dto.AuthDtos.AuthResponse;
import com.harsh.hospital.dto.AuthDtos.LoginRequest;
import com.harsh.hospital.security.AppUserDetails;
import com.harsh.hospital.security.JwtService;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.objenesis.ObjenesisStd;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

class AuthServiceMutaGate3Test {

    static class RecordingJwt extends JwtService {
        static final List<AppUserDetails> RECEIVED = new ArrayList<>();

        RecordingJwt() {
            super(null);
        }

        @Override
        public String generateToken(AppUserDetails user) {
            RECEIVED.add(user);
            return "token-for-" + user.getUsername();
        }
    }

    @Test
    void loginPassesCredentialsToManagerAndBuildsResponseFromPrincipal() {
        RecordingJwt.RECEIVED.clear();

        User user = User.builder()
                .username("alice")
                .password("hashed")
                .role(Role.ADMIN)
                .enabled(true)
                .build();
        AppUserDetails principal = new AppUserDetails(user);

        List<Authentication> requests = new ArrayList<>();
        AuthenticationManager manager = authentication -> {
            requests.add(authentication);
            return new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        };

        // Instantiate without running the constructor (it requires real JwtProperties).
        JwtService jwt = new ObjenesisStd().newInstance(RecordingJwt.class);

        AuthService service = new AuthService(manager, jwt, null, null, null);

        AuthResponse response = service.login(new LoginRequest("alice", "secret-pw"));

        assertEquals(1, requests.size());
        assertEquals("alice", requests.get(0).getPrincipal());
        assertEquals("secret-pw", requests.get(0).getCredentials());

        assertEquals(1, RecordingJwt.RECEIVED.size());
        assertSame(principal, RecordingJwt.RECEIVED.get(0));

        AuthResponse expected = AuthResponse.bearer("token-for-alice", "alice", "ADMIN");
        assertEquals(expected, response);
        assertEquals("token-for-alice", response.token());
        assertEquals("alice", response.username());
        assertEquals("ADMIN", response.role());
        assertEquals(expected.tokenType(), response.tokenType());
    }
}
