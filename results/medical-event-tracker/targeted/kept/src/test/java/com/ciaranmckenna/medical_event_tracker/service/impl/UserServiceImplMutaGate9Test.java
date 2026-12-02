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

class UserServiceImplMutaGate9Test {

    @Test
    void getUserProfile_whenUserMissing_throwsUsernameNotFoundException() {
        UserRepository userRepository = Mockito.mock(UserRepository.class);
        PasswordEncoder passwordEncoder = Mockito.mock(PasswordEncoder.class);
        JwtService jwtService = Mockito.mock(JwtService.class);
        UserServiceImpl service = new UserServiceImpl(userRepository, passwordEncoder, jwtService);

        UUID id = UUID.randomUUID();
        Mockito.when(userRepository.findById(id)).thenReturn(Optional.empty());

        UsernameNotFoundException ex = assertThrows(
            UsernameNotFoundException.class,
            () -> service.getUserProfile(id)
        );

        assertEquals("User not found", ex.getMessage());
    }
}
