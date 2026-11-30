package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.harsh.hospital.repository.UserRepository;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

class CustomUserDetailsServiceMutaGate1Test {

    @Test
    void loadUserByUsernameThrowsWithUsernameInMessageWhenUserMissing() {
        List<Object> requestedUsernames = new ArrayList<>();

        UserRepository repository = (UserRepository) Proxy.newProxyInstance(
                UserRepository.class.getClassLoader(),
                new Class<?>[] {UserRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByUsername")) {
                        requestedUsernames.add(args[0]);
                        return Optional.empty();
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        CustomUserDetailsService service = new CustomUserDetailsService(repository);

        UsernameNotFoundException ex = assertThrows(
                UsernameNotFoundException.class, () -> service.loadUserByUsername("bob"));

        assertEquals("User not found: bob", ex.getMessage());
        assertEquals(List.of("bob"), requestedUsernames);
    }
}
