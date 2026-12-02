package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.repository.UserRepository;
import com.ciaranmckenna.medical_event_tracker.service.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UserServiceImplMutaGate8Test {

    @Test
    void findByUsernameOrEmail_whenNotFound_throwsUsernameNotFoundException() {
        UserRepository userRepository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        JwtService jwtService = mock(JwtService.class);

        when(userRepository.findByUsernameOrEmail("ghost", "ghost")).thenReturn(Optional.empty());

        UserServiceImpl service = new UserServiceImpl(userRepository, passwordEncoder, jwtService);

        UsernameNotFoundException exception = assertThrows(
            UsernameNotFoundException.class,
            () -> service.findByUsernameOrEmail("ghost")
        );

        assertEquals("User not found", exception.getMessage());
    }
}
