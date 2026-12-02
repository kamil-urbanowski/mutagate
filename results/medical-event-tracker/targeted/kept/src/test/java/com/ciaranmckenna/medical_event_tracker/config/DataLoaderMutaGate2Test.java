package com.ciaranmckenna.medical_event_tracker.config;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DataLoaderMutaGate2Test {

    private static class FakeEncoder implements PasswordEncoder {
        @Override
        public String encode(CharSequence rawPassword) {
            return "encoded-" + rawPassword;
        }

        @Override
        public boolean matches(CharSequence rawPassword, String encodedPassword) {
            return encode(rawPassword).equals(encodedPassword);
        }
    }

    @Test
    void savedUsersHaveEmailsSet() throws Exception {
        List<User> saved = new ArrayList<>();

        UserRepository repository = (UserRepository) Proxy.newProxyInstance(
                UserRepository.class.getClassLoader(),
                new Class<?>[]{UserRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "count":
                            return 0L;
                        case "save":
                            saved.add((User) args[0]);
                            return args[0];
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        case "toString":
                            return "FakeUserRepository";
                        default:
                            return null;
                    }
                });

        new DataLoader(repository, new FakeEncoder()).run();

        assertEquals(4, saved.size());
        assertEquals("testuser", saved.get(0).getUsername());
        assertEquals("test@example.com", saved.get(0).getEmail());
        assertEquals("admin", saved.get(1).getUsername());
        assertEquals("admin@example.com", saved.get(1).getEmail());
        assertEquals("doctor", saved.get(2).getUsername());
        assertEquals("doctor@example.com", saved.get(2).getEmail());
        assertEquals("primaryuser", saved.get(3).getUsername());
        assertEquals("primaryuser@example.com", saved.get(3).getEmail());
    }
}
