package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PatientMutaGate19Test {

    @Test
    void toString_containsAllFieldsInExpectedFormat() {
        Patient patient = new Patient("John", "Doe", LocalDate.of(1990, 1, 1), Patient.Gender.MALE, null);

        String expected = "Patient{id=null, firstName='John', lastName='Doe', "
                + "dateOfBirth=1990-01-01, gender=MALE, active=true}";

        assertEquals(expected, patient.toString());
    }
}
