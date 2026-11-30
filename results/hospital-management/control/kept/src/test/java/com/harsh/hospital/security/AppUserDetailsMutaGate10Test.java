package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import org.junit.jupiter.api.Test;

class AppUserDetailsMutaGate10Test {

    @Test
    void getRole_returnsRoleOfUserForEveryRole() {
        for (Role role : Role.values()) {
            User user = User.builder()
                    .id(1L)
                    .username("u")
                    .password("p")
                    .role(role)
                    .enabled(true)
                    .build();

            AppUserDetails details = new AppUserDetails(user);

            assertSame(role, details.getRole());
            assertEquals("ROLE_" + role.name(),
                    details.getAuthorities().iterator().next().getAuthority());
        }
    }
}
