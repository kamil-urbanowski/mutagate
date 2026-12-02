package com.ciaranmckenna.medical_event_tracker.config;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class DataLoaderMutaGate1Test {

    @Test
    void constructorStoresBothDependenciesAndTheyAreUsedByRun() throws Exception {
        List<User> saved = new ArrayList<>();
        AtomicInteger encodeCalls = new AtomicInteger();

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
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        case "toString":
                            return "repositoryFake";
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
                            encodeCalls.incrementAndGet();
                            return "enc:" + args[0];
                        case "matches":
                            return false;
                        case "upgradeEncoding":
                            return false;
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        case "toString":
                            return "encoderFake";
                        default:
                            return null;
                    }
                });

        DataLoader loader = new DataLoader(repository, encoder);
        assertNotNull(loader);

        loader.run();

        assertEquals(4, saved.size());
        assertEquals(1, encodeCalls.get());
        for (User user : saved) {
            assertEquals("enc:Password123!", user.getPassword());
        }
    }
}
