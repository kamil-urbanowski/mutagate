package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.AuthResponse;
import com.ciaranmckenna.medical_event_tracker.dto.RegisterRequest;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.UserRepository;
import com.ciaranmckenna.medical_event_tracker.service.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplMutaGate1Test {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void registerUser_savesEncodedPasswordAndComputesExpiryFromConfiguredValue() {
        ReflectionTestUtils.setField(userService, "jwtExpirationMs", 3600000L);

        RegisterRequest request = new RegisterRequest(
            "newuser", "newuser@example.com", "RawPassword123!", "Jane", "Smith");

        when(passwordEncoder.encode("RawPassword123!")).thenReturn("ENCODED");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwtService.generateToken(any(User.class))).thenReturn("token-xyz");

        LocalDateTime before = LocalDateTime.now();
        AuthResponse response = userService.registerUser(request);
        LocalDateTime after = LocalDateTime.now();

        ArgumentCaptor<User> savedCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(savedCaptor.capture());
        User saved = savedCaptor.getValue();

        assertEquals("newuser", saved.getUsername());
        assertEquals("newuser@example.com", saved.getEmail());
        assertEquals("ENCODED", saved.getPassword());
        assertEquals("Jane", saved.getFirstName());
        assertEquals("Smith", saved.getLastName());

        verify(jwtService).generateToken(saved);

        assertEquals("token-xyz", response.token());
        assertEquals("newuser", response.username());
        assertEquals("newuser@example.com", response.email());
        assertEquals("Jane", response.firstName());
        assertEquals("Smith", response.lastName());

        assertNotNull(response.expiresAt());
        assertFalse(response.expiresAt().isBefore(before.plusSeconds(3600)));
        assertFalse(response.expiresAt().isAfter(after.plusSeconds(3600)));
    }
}
