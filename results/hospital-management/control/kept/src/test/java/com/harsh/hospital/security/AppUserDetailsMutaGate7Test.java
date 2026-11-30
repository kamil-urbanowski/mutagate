package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import org.junit.jupiter.api.Test;

class AppUserDetailsMutaGate7Test {

    @Test
    void isCredentialsNonExpired_isTrueRegardlessOfRoleOrEnabledState() {
        for (Role role : Role.values()) {
            for (boolean enabled : new boolean[] {true, false}) {
                User user = User.builder()
                        .id(1L)
                        .username("user")
                        .password("pw")
                        .role(role)
                        .enabled(enabled)
                        .build();

                AppUserDetails details = new AppUserDetails(user);

                assertTrue(
                        details.isCredentialsNonExpired(),
                        "credentials should be non-expired for role " + role + ", enabled=" + enabled);
            }
        }
    }
}
