package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.dto.UserProfileResponse;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.UserRepository;
import com.ciaranmckenna.medical_event_tracker.service.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class UserServiceImplMutaGate5Test {

    @Test
    void getUserProfile_mapsUserFieldsAndThrowsWhenMissing() {
        UserRepository userRepository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        JwtService jwtService = mock(JwtService.class);
        UserServiceImpl service = new UserServiceImpl(userRepository, passwordEncoder, jwtService);

        UUID id = UUID.randomUUID();
        LocalDateTime created = LocalDateTime.of(2024, 1, 2, 3, 4, 5);
        LocalDateTime updated = LocalDateTime.of(2024, 6, 7, 8, 9, 10);

        User user = new User("medicaluser", "medicaluser@example.com", "encodedPassword", "John", "Doe");
        user.setId(id);
        user.setRole(User.Role.ADMIN);
        user.setEnabled(true);
        user.setCreatedAt(created);
        user.setUpdatedAt(updated);

        when(userRepository.findById(id)).thenReturn(Optional.of(user));

        UserProfileResponse response = service.getUserProfile(id);

        assertNotNull(response);
        assertEquals(id, response.id());
        assertEquals("medicaluser", response.username());
        assertEquals("medicaluser@example.com", response.email());
        assertEquals("John", response.firstName());
        assertEquals("Doe", response.lastName());
        assertEquals(User.Role.ADMIN, response.role());
        assertEquals(true, response.enabled());
        assertEquals(created, response.createdAt());
        assertEquals(updated, response.updatedAt());

        verify(userRepository).findById(id);
        verifyNoMoreInteractions(userRepository);

        UUID missingId = UUID.randomUUID();
        when(userRepository.findById(missingId)).thenReturn(Optional.empty());

        UsernameNotFoundException ex = assertThrows(
            UsernameNotFoundException.class,
            () -> service.getUserProfile(missingId)
        );
        assertEquals("User not found", ex.getMessage());
    }
}
