package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import com.harsh.hospital.dto.AuthDtos.AuthResponse;
import com.harsh.hospital.dto.AuthDtos.LoginRequest;
import com.harsh.hospital.repository.PatientRepository;
import com.harsh.hospital.repository.UserRepository;
import com.harsh.hospital.security.AppUserDetails;
import com.harsh.hospital.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.objenesis.ObjenesisStd;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

class AuthServiceMutaGate1Test {

    /** JwtService stub; instantiated without running the real constructor. */
    public static class StubJwtService extends JwtService {
        StubJwtService() {
            super(null);
        }

        @Override
        public String generateToken(AppUserDetails user) {
            return "token-for-" + user.getUsername();
        }
    }

    @Test
    void loginReturnsResponseWithTokenUsernameAndRole() {
        User user = User.builder()
                .username("alice")
                .password("encoded")
                .role(Role.DOCTOR)
                .enabled(true)
                .build();
        AppUserDetails principal = new AppUserDetails(user);

        AuthenticationManager manager = authentication ->
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());

        JwtService jwt = new ObjenesisStd().newInstance(StubJwtService.class);

        AuthService service = new AuthService(
                manager, jwt, (UserRepository) null, (PatientRepository) null, (PasswordEncoder) null);

        AuthResponse response = service.login(new LoginRequest("alice", "secret"));

        assertNotNull(response);
        assertEquals("token-for-alice", response.token());
        assertEquals("alice", response.username());
        assertEquals("DOCTOR", response.role());
    }
}
