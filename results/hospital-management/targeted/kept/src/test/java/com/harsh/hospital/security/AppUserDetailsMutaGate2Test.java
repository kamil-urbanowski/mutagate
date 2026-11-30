package com.harsh.hospital.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.harsh.hospital.domain.Doctor;
import com.harsh.hospital.domain.Role;
import com.harsh.hospital.domain.User;
import org.junit.jupiter.api.Test;

class AppUserDetailsMutaGate2Test {

    @Test
    void getDoctorId_returnsLinkedDoctorId_andNullWhenNoDoctor() {
        Doctor doctor = Doctor.builder().id(42L).build();
        User withDoctor = User.builder()
                .id(7L)
                .username("drsmith")
                .password("pw")
                .role(Role.DOCTOR)
                .enabled(true)
                .doctor(doctor)
                .build();

        AppUserDetails details = new AppUserDetails(withDoctor);
        assertEquals(Long.valueOf(42L), details.getDoctorId());

        User withoutDoctor = User.builder()
                .id(8L)
                .username("admin")
                .password("pw")
                .role(Role.ADMIN)
                .enabled(true)
                .build();

        assertNull(new AppUserDetails(withoutDoctor).getDoctorId());
    }
}
