package com.ciaranmckenna.medical_event_tracker.config;

import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DataLoaderMutaGate1Test {

    @Test
    void runSavesUsersWithExpectedUsernames() throws Exception {
        List<User> saved = new ArrayList<>();

        UserRepository repository = (UserRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{UserRepository.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if (name.equals("count")) {
                        return 0L;
                    }
                    if (name.equals("save")) {
                        saved.add((User) args[0]);
                        return args[0];
                    }
                    if (name.equals("toString")) {
                        return "UserRepositoryStub";
                    }
                    if (name.equals("hashCode")) {
                        return System.identityHashCode(proxy);
                    }
                    if (name.equals("equals")) {
                        return proxy == args[0];
                    }
                    Class<?> rt = method.getReturnType();
                    if (rt == boolean.class) {
                        return false;
                    }
                    if (rt == long.class) {
                        return 0L;
                    }
                    if (rt == int.class) {
                        return 0;
                    }
                    return null;
                });

        PasswordEncoder encoder = (PasswordEncoder) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{PasswordEncoder.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if (name.equals("encode")) {
                        return "encoded";
                    }
                    if (name.equals("toString")) {
                        return "EncoderStub";
                    }
                    if (name.equals("hashCode")) {
                        return System.identityHashCode(proxy);
                    }
                    if (name.equals("equals")) {
                        return proxy == args[0];
                    }
                    Class<?> rt = method.getReturnType();
                    if (rt == boolean.class) {
                        return false;
                    }
                    return null;
                });

        new DataLoader(repository, encoder).run();

        assertEquals(4, saved.size());
        assertEquals("testuser", saved.get(0).getUsername());
        assertEquals("admin", saved.get(1).getUsername());
        assertEquals("doctor", saved.get(2).getUsername());
        assertEquals("primaryuser", saved.get(3).getUsername());
    }
}
