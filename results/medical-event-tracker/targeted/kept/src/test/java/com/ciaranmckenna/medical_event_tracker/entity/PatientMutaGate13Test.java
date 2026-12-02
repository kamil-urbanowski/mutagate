package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PatientMutaGate13Test {

    @Test
    void getGender_returnsGenderSetViaConstructorAndSetter() {
        Patient patient = new Patient("John", "Doe", LocalDate.of(1990, 1, 1),
                Patient.Gender.MALE, new User());
        assertEquals(Patient.Gender.MALE, patient.getGender());

        patient.setGender(Patient.Gender.FEMALE);
        assertEquals(Patient.Gender.FEMALE, patient.getGender());
    }
}
