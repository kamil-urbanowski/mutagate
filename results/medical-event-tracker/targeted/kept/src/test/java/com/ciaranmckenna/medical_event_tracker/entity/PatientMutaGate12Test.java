package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PatientMutaGate12Test {

    @Test
    void getDateOfBirth_returnsValueSetViaConstructorAndSetter() {
        LocalDate original = LocalDate.of(1990, 1, 1);
        Patient patient = new Patient("John", "Doe", original, Patient.Gender.MALE, new User());
        assertEquals(original, patient.getDateOfBirth());

        LocalDate updated = LocalDate.of(1985, 6, 15);
        patient.setDateOfBirth(updated);
        assertEquals(updated, patient.getDateOfBirth());
    }
}
