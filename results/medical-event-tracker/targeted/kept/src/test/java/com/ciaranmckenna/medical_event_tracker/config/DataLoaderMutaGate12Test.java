package com.ciaranmckenna.medical_event_tracker.config;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataLoaderMutaGate12Test {

    @Test
    void emptyRepositoryGetsFourUsersSaved() throws Exception {
        List<User> saved = new ArrayList<>();

        UserRepository repository = (UserRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {UserRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "count":
                            return (long) saved.size();
                        case "save":
                            saved.add((User) args[0]);
                            return args[0];
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        case "toString":
                            return "fakeUserRepository";
                        default:
                            return null;
                    }
                });

        PasswordEncoder encoder = (PasswordEncoder) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {PasswordEncoder.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "encode":
                            return "encoded-" + args[0];
                        case "matches":
                            return false;
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        case "toString":
                            return "fakeEncoder";
                        default:
                            return null;
                    }
                });

        new DataLoader(repository, encoder).run();

        assertEquals(4, saved.size());
        List<String> names = new ArrayList<>();
        for (User u : saved) {
            names.add(u.getUsername());
        }
        assertTrue(names.contains("testuser"));
        assertTrue(names.contains("admin"));
        assertTrue(names.contains("doctor"));
        assertTrue(names.contains("primaryuser"));
    }
}
