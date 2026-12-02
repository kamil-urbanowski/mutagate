package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PatientMutaGate1Test {

    @Test
    void toString_hasExactFormatAndExcludesOtherFields() {
        Patient patient = new Patient("John", "Doe", LocalDate.of(1990, 1, 1),
                Patient.Gender.MALE, new User());
        patient.setNotes("secret notes");
        patient.setActive(false);

        String expected = "Patient{id=null, firstName='John', lastName='Doe', "
                + "dateOfBirth=1990-01-01, gender=MALE, active=false}";

        assertEquals(expected, patient.toString());
    }
}
