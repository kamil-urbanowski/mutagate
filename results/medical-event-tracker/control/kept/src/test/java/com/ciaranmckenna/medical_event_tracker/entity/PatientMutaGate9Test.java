package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientMutaGate9Test {

    @Test
    void getDateOfBirth_reflectsDefaultSetterAndReplacement() {
        Patient defaultPatient = new Patient();
        assertNull(defaultPatient.getDateOfBirth());

        LocalDate first = LocalDate.of(1975, 3, 20);
        defaultPatient.setDateOfBirth(first);
        assertSame(first, defaultPatient.getDateOfBirth());

        LocalDate second = LocalDate.of(2001, 12, 31);
        defaultPatient.setDateOfBirth(second);
        assertEquals(second, defaultPatient.getDateOfBirth());

        Patient constructed = new Patient("Ann", "Lee", first, Patient.Gender.FEMALE, null);
        assertEquals(first, constructed.getDateOfBirth());

        constructed.setDateOfBirth(null);
        assertNull(constructed.getDateOfBirth());
    }
}
