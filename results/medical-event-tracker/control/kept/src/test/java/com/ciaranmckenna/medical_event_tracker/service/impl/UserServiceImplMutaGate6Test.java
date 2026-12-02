package com.ciaranmckenna.medical_event_tracker.service.impl;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.UserRepository;
import com.ciaranmckenna.medical_event_tracker.service.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserServiceImplMutaGate6Test {

    @Test
    void findByUsername_returnsUserWhenFoundAndThrowsWithUsernameInMessageWhenMissing() {
        User existing = new User("medicaluser", "medicaluser@example.com", "encodedPassword", "John", "Doe");

        InvocationHandler handler = (proxy, method, args) -> {
            if (method.getName().equals("findByUsername")) {
                if ("medicaluser".equals(args[0])) {
                    return Optional.of(existing);
                }
                return Optional.empty();
            }
            throw new UnsupportedOperationException(method.getName());
        };

        UserRepository repository = (UserRepository) Proxy.newProxyInstance(
            UserRepository.class.getClassLoader(),
            new Class<?>[] {UserRepository.class},
            handler);

        UserServiceImpl service = new UserServiceImpl(repository, (PasswordEncoder) null, (JwtService) null);

        assertSame(existing, service.findByUsername("medicaluser"));

        UsernameNotFoundException ex = assertThrows(
            UsernameNotFoundException.class,
            () -> service.findByUsername("ghost"));
        assertEquals("User not found with username: ghost", ex.getMessage());
    }
}
