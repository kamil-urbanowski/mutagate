package com.ciaranmckenna.medical_event_tracker.config;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DataLoaderMutaGate5Test {

    @Test
    void runSavesUsersWithLastNamesSet() throws Exception {
        List<User> saved = new ArrayList<>();

        UserRepository repository = (UserRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{UserRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "count":
                            return (long) saved.size();
                        case "save":
                            saved.add((User) args[0]);
                            return args[0];
                        case "toString":
                            return "repositoryStub";
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        default:
                            return null;
                    }
                });

        PasswordEncoder encoder = (PasswordEncoder) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{PasswordEncoder.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "encode":
                            return "encoded-" + args[0];
                        case "matches":
                            return Boolean.FALSE;
                        case "upgradeEncoding":
                            return Boolean.FALSE;
                        case "toString":
                            return "encoderStub";
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        default:
                            return null;
                    }
                });

        new DataLoader(repository, encoder).run();

        assertEquals(4, saved.size());
        assertEquals("testuser", saved.get(0).getUsername());
        assertEquals("User", saved.get(0).getLastName());
        assertEquals("admin", saved.get(1).getUsername());
        assertEquals("User", saved.get(1).getLastName());
        assertEquals("doctor", saved.get(2).getUsername());
        assertEquals("Smith", saved.get(2).getLastName());
        assertEquals("primaryuser", saved.get(3).getUsername());
        assertEquals("User", saved.get(3).getLastName());
    }
}
