package com.harsh.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.harsh.hospital.domain.Patient;
import com.harsh.hospital.domain.User;
import com.harsh.hospital.dto.AuthDtos.RegisterRequest;
import com.harsh.hospital.exception.ConflictException;
import com.harsh.hospital.repository.PatientRepository;
import com.harsh.hospital.repository.UserRepository;
import com.harsh.hospital.security.AppUserDetails;
import com.harsh.hospital.security.JwtService;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

class AuthServiceMutaGate2Test {

    @Test
    void registerRejectsExistingUsernameWithoutSavingAnything() {
        AuthenticationManager authenticationManager = mock(AuthenticationManager.class);
        JwtService jwtService = mock(JwtService.class);
        UserRepository userRepository = mock(UserRepository.class);
        PatientRepository patientRepository = mock(PatientRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        when(userRepository.existsByUsername("taken")).thenReturn(true);

        AuthService service = new AuthService(
                authenticationManager, jwtService, userRepository, patientRepository, passwordEncoder);

        RegisterRequest request = new RegisterRequest(
                "taken",
                "password123",
                "Some Person",
                "some@example.com",
                "12345",
                LocalDate.of(1990, 1, 1),
                "F");

        ConflictException ex = assertThrows(ConflictException.class, () -> service.register(request));
        assertEquals("Username already taken: taken", ex.getMessage());

        verify(patientRepository, never()).save(any(Patient.class));
        verify(userRepository, never()).save(any(User.class));
        verify(jwtService, never()).generateToken(any(AppUserDetails.class));
    }
}
