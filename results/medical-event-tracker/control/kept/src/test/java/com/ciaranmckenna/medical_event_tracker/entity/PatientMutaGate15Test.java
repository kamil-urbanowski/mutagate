package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientMutaGate15Test {

    @Test
    void getUser_returnsSameInstanceFromConstructorAndSetter_andNullByDefault() {
        Patient defaultPatient = new Patient();
        assertNull(defaultPatient.getUser());

        User first = new User();
        User second = new User();

        Patient patient = new Patient("John", "Doe", LocalDate.of(1990, 1, 1), Patient.Gender.MALE, first);
        assertSame(first, patient.getUser());

        patient.setUser(second);
        assertSame(second, patient.getUser());

        patient.setUser(null);
        assertNull(patient.getUser());
    }
}
