package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import org.junit.jupiter.api.Test;

class AppUserDetailsMutaGate4Test {

    @Test
    void getUsername_returnsUsernameOfUser_notPasswordAndIndependentOfRole() {
        User doctorUser = User.builder()
                .id(1L)
                .username("dr.house")
                .password("secret-pw")
                .role(Role.DOCTOR)
                .enabled(false)
                .build();
        User adminUser = User.builder()
                .id(2L)
                .username("root-admin")
                .password("another-pw")
                .role(Role.ADMIN)
                .enabled(true)
                .build();

        AppUserDetails doctorDetails = new AppUserDetails(doctorUser);
        AppUserDetails adminDetails = new AppUserDetails(adminUser);

        assertEquals("dr.house", doctorDetails.getUsername());
        assertEquals("root-admin", adminDetails.getUsername());
        assertNotEquals(doctorDetails.getPassword(), doctorDetails.getUsername());
        assertNotEquals(doctorDetails.getUsername(), adminDetails.getUsername());

        // later changes to the source user must not affect the captured username
        doctorUser.setUsername("changed");
        assertEquals("dr.house", doctorDetails.getUsername());
    }
}
