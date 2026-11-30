package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertFalse;

import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import org.junit.jupiter.api.Test;

class AppUserDetailsMutaGate10Test {

    @Test
    void isEnabled_returnsFalse_whenUserDisabled() {
        User user = User.builder()
                .id(1L)
                .username("bob")
                .password("pw")
                .role(Role.DOCTOR)
                .enabled(false)
                .build();

        AppUserDetails details = new AppUserDetails(user);

        assertFalse(details.isEnabled());
    }
}
