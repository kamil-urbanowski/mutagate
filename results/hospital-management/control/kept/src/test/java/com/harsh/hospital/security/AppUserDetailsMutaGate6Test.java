package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import org.junit.jupiter.api.Test;

class AppUserDetailsMutaGate6Test {

    @Test
    void isAccountNonLocked_isTrueRegardlessOfRoleAndEnabledState() {
        for (Role role : Role.values()) {
            for (boolean enabled : new boolean[] {true, false}) {
                User user = User.builder()
                        .id(1L)
                        .username("user-" + role.name())
                        .password("pw")
                        .role(role)
                        .enabled(enabled)
                        .build();

                AppUserDetails details = new AppUserDetails(user);

                assertTrue(
                        details.isAccountNonLocked(),
                        "account should be non-locked for role " + role + " enabled=" + enabled);
            }
        }
    }
}
