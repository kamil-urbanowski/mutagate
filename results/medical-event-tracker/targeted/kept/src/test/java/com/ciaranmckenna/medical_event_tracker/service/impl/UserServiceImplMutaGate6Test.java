package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.repository.UserRepository;
import com.ciaranmckenna.medical_event_tracker.service.JwtService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceImplMutaGate6Test {

    @Test
    void deleteUser_userNotFound_throwsUsernameNotFoundException() {
        UserRepository userRepository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        JwtService jwtService = mock(JwtService.class);
        UserServiceImpl service = new UserServiceImpl(userRepository, passwordEncoder, jwtService);

        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        UsernameNotFoundException ex = assertThrows(
            UsernameNotFoundException.class,
            () -> service.deleteUser(id)
        );

        assertEquals("User not found", ex.getMessage());
        verify(userRepository, never()).save(Mockito.any());
    }
}
