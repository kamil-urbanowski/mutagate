package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.harsh.hospital.repository.UserRepository;
import java.lang.reflect.Proxy;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

class CustomUserDetailsServiceMutaGate1Test {

    @Test
    void loadUserByUsernameThrowsUsernameNotFoundExceptionWithMessageWhenUserMissing() {
        UserRepository repository = (UserRepository) Proxy.newProxyInstance(
                UserRepository.class.getClassLoader(),
                new Class<?>[] {UserRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByUsername")) {
                        return Optional.empty();
                    }
                    if (method.getName().equals("toString")) {
                        return "UserRepositoryStub";
                    }
                    if (method.getName().equals("hashCode")) {
                        return 1;
                    }
                    if (method.getName().equals("equals")) {
                        return proxy == args[0];
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        CustomUserDetailsService service = new CustomUserDetailsService(repository);

        UsernameNotFoundException ex =
                assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("ghost"));
        assertEquals("User not found: ghost", ex.getMessage());
    }
}
