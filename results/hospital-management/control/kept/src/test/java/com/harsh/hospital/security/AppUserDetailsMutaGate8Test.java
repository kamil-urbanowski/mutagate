package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import org.junit.jupiter.api.Test;

class AppUserDetailsMutaGate8Test {

    @Test
    void isEnabled_reflectsUserEnabledFlag_andOtherAccountFlagsStayTrue() {
        User enabledUser = User.builder()
                .id(1L)
                .username("enabled")
                .password("x")
                .role(Role.ADMIN)
                .enabled(true)
                .build();
        User disabledUser = User.builder()
                .id(2L)
                .username("disabled")
                .password("x")
                .role(Role.ADMIN)
                .enabled(false)
                .build();

        AppUserDetails enabledDetails = new AppUserDetails(enabledUser);
        AppUserDetails disabledDetails = new AppUserDetails(disabledUser);

        assertTrue(enabledDetails.isEnabled());
        assertFalse(disabledDetails.isEnabled());

        assertTrue(disabledDetails.isAccountNonExpired());
        assertTrue(disabledDetails.isAccountNonLocked());
        assertTrue(disabledDetails.isCredentialsNonExpired());
    }
}
