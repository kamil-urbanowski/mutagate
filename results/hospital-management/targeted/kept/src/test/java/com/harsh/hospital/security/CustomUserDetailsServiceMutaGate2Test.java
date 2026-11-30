package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.harsh.hospital.domain.User;
import com.harsh.hospital.repository.UserRepository;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;

class CustomUserDetailsServiceMutaGate2Test {

    @Test
    void loadUserByUsernameReturnsNonNullUserDetailsForExistingUser() throws Exception {
        User user = new User();
        user.setUsername("alice");
        try {
            Field roleField = User.class.getDeclaredField("role");
            if (roleField.getType().isEnum()) {
                roleField.setAccessible(true);
                roleField.set(user, roleField.getType().getEnumConstants()[0]);
            }
        } catch (NoSuchFieldException ignored) {
            // no role field; nothing to set
        }

        UserRepository repository = (UserRepository) Proxy.newProxyInstance(
                UserRepository.class.getClassLoader(),
                new Class<?>[] {UserRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByUsername")) {
                        return "alice".equals(args[0]) ? Optional.of(user) : Optional.empty();
                    }
                    if (method.getName().equals("hashCode")) {
                        return System.identityHashCode(proxy);
                    }
                    if (method.getName().equals("equals")) {
                        return proxy == args[0];
                    }
                    if (method.getName().equals("toString")) {
                        return "UserRepositoryStub";
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        CustomUserDetailsService service = new CustomUserDetailsService(repository);

        UserDetails details = service.loadUserByUsername("alice");

        assertNotNull(details);
        assertInstanceOf(AppUserDetails.class, details);
        assertEquals("alice", details.getUsername());
    }
}
