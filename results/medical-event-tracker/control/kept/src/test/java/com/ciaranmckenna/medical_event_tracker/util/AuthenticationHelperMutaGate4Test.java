package com.ciaranmckenna.medical_event_tracker.util;

import com.ciaranmckenna.medical_event_tracker.entity.Patient;
import com.ciaranmckenna.medical_event_tracker.entity.User;
import com.ciaranmckenna.medical_event_tracker.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthenticationHelperMutaGate4Test {

    @Test
    void ownsPatientComparesPatientOwnerIdWithCurrentUserId() {
        User current = new User("alice", "alice@example.com", "pw", "Alice", "A");
        current.setId(UUID.randomUUID());

        User other = new User("bob", "bob@example.com", "pw", "Bob", "B");
        other.setId(UUID.randomUUID());

        UserService userService = (UserService) Proxy.newProxyInstance(
                UserService.class.getClassLoader(),
                new Class<?>[]{UserService.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("findByUsername") && "alice".equals(args[0])) {
                        return current;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        Patient ownedPatient = new Patient("P", "One", LocalDate.of(2000, 1, 1), Patient.Gender.OTHER, current);
        ownedPatient.setUser(current);
        Patient otherPatient = new Patient("P", "Two", LocalDate.of(2001, 2, 2), Patient.Gender.OTHER, other);
        otherPatient.setUser(other);

        // Owner is a distinct User instance with the same id as the current user
        User sameIdUser = new User("alias", "alias@example.com", "pw", "Al", "Ias");
        sameIdUser.setId(current.getId());
        Patient sameIdPatient = new Patient("P", "Three", LocalDate.of(2002, 3, 3), Patient.Gender.OTHER, sameIdUser);
        sameIdPatient.setUser(sameIdUser);

        AuthenticationHelper helper = new AuthenticationHelper(userService);

        try {
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("alice", "pw", List.of()));

            assertTrue(helper.ownsPatient(ownedPatient));
            assertFalse(helper.ownsPatient(otherPatient));
            assertTrue(helper.ownsPatient(sameIdPatient));
            assertFalse(helper.ownsPatient(null));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
