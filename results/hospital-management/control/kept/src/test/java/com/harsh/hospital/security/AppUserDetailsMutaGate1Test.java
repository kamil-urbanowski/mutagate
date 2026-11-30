package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.harsh.hospital.domain.Doctor;
import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

class AppUserDetailsMutaGate1Test {

    @Test
    void constructor_copiesDoctorFieldsAndLeavesPatientIdNull_whenDisabledDoctorUser() {
        Doctor doctor = Doctor.builder().id(7L).build();
        User user = User.builder()
                .id(42L)
                .username("drsmith")
                .password("secret-hash")
                .role(Role.DOCTOR)
                .enabled(false)
                .doctor(doctor)
                .build();

        AppUserDetails details = new AppUserDetails(user);

        assertEquals(42L, details.getUserId());
        assertEquals("drsmith", details.getUsername());
        assertEquals("secret-hash", details.getPassword());
        assertEquals(Role.DOCTOR, details.getRole());
        assertFalse(details.isEnabled());
        assertEquals(7L, details.getDoctorId());
        assertNull(details.getPatientId());

        List<String> authorities = details.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
        assertEquals(List.of("ROLE_DOCTOR"), authorities);

        assertTrue(details.isAccountNonExpired());
        assertTrue(details.isAccountNonLocked());
        assertTrue(details.isCredentialsNonExpired());
    }
}
