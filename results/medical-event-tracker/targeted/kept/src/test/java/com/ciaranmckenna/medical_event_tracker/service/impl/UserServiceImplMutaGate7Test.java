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

class UserServiceImplMutaGate7Test {

    @Test
    void findByUsername_missingUser_throwsUsernameNotFoundExceptionWithMessage() {
        UserRepository userRepository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        JwtService jwtService = mock(JwtService.class);
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        UserServiceImpl service = new UserServiceImpl(userRepository, passwordEncoder, jwtService);

        UsernameNotFoundException ex = assertThrows(
            UsernameNotFoundException.class,
            () -> service.findByUsername("ghost")
        );

        assertEquals("User not found with username: ghost", ex.getMessage());
    }
}
