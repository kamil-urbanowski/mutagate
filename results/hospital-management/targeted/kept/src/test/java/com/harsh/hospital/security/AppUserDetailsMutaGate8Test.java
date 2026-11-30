package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import org.junit.jupiter.api.Test;

class AppUserDetailsMutaGate8Test {

    @Test
    void isCredentialsNonExpired_returnsTrue() {
        User user = User.builder()
                .id(1L)
                .username("bob")
                .password("secret")
                .role(Role.ADMIN)
                .enabled(true)
                .build();

        AppUserDetails details = new AppUserDetails(user);

        assertTrue(details.isCredentialsNonExpired());
    }
}
