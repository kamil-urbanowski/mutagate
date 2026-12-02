package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.AuthResponse;
import com.ciaranmckenna.medical_event_tracker.dto.LoginRequest;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.UserRepository;
import com.ciaranmckenna.medical_event_tracker.service.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceImplMutaGate3Test {

    @Test
    void authenticateUser_usesConfiguredExpirationAndPassesCredentialsThrough() {
        UserRepository userRepository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        JwtService jwtService = mock(JwtService.class);

        UserServiceImpl service = new UserServiceImpl(userRepository, passwordEncoder, jwtService);
        ReflectionTestUtils.setField(service, "jwtExpirationMs", 3600000L);

        User user = new User("medicaluser", "medicaluser@example.com", "encodedPassword", "John", "Doe");
        UUID id = UUID.randomUUID();
        user.setId(id);

        String login = "medicaluser@example.com";
        when(userRepository.findByUsernameOrEmail(login, login)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("RawPassword1!", "encodedPassword")).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("the-token");

        LocalDateTime before = LocalDateTime.now();
        AuthResponse response = service.authenticateUser(new LoginRequest(login, "RawPassword1!"));
        LocalDateTime after = LocalDateTime.now();

        assertNotNull(response);
        assertEquals(id, response.id());
        assertEquals("medicaluser", response.username());
        assertEquals("medicaluser@example.com", response.email());
        assertEquals("John", response.firstName());
        assertEquals("Doe", response.lastName());
        assertEquals(user.getRole(), response.role());
        assertEquals("the-token", response.token());

        LocalDateTime expiresAt = response.expiresAt();
        assertNotNull(expiresAt);
        assertFalse(expiresAt.isBefore(before.plusSeconds(3600)));
        assertFalse(expiresAt.isAfter(after.plusSeconds(3600)));
        assertTrue(expiresAt.isAfter(before.plusSeconds(3500)));

        verify(userRepository).findByUsernameOrEmail(login, login);
        verify(passwordEncoder).matches("RawPassword1!", "encodedPassword");
        verify(jwtService).generateToken(user);
    }
}
