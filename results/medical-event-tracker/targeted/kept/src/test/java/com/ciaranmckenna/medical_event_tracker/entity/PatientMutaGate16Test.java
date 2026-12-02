package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertSame;

class PatientMutaGate16Test {

    @Test
    void getUser_returnsUserPassedToConstructor() {
        User user = new User();
        Patient patient = new Patient("John", "Doe", LocalDate.of(1990, 1, 1), Patient.Gender.MALE, user);

        assertSame(user, patient.getUser());
    }
}
