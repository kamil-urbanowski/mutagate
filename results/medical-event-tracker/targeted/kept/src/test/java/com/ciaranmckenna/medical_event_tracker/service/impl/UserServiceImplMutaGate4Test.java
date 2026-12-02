package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.UserRepository;
import com.ciaranmckenna.medical_event_tracker.service.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UserServiceImplMutaGate4Test {

    @Test
    void findByUsernameOrEmail_returnsUserFromRepository() {
        UserRepository userRepository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        JwtService jwtService = mock(JwtService.class);

        UserServiceImpl service = new UserServiceImpl(userRepository, passwordEncoder, jwtService);

        User user = new User("medicaluser", "medicaluser@example.com", "encodedPassword", "John", "Doe");
        when(userRepository.findByUsernameOrEmail("medicaluser", "medicaluser")).thenReturn(Optional.of(user));

        User result = service.findByUsernameOrEmail("medicaluser");

        assertSame(user, result);
    }
}
