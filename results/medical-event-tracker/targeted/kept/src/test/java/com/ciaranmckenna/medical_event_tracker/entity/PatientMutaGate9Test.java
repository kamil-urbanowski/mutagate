package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PatientMutaGate9Test {

    @Test
    void getAgeInYears_returnsCurrentYearMinusBirthYear() {
        int birthYear = LocalDate.now().getYear() - 30;
        Patient patient = new Patient();
        patient.setDateOfBirth(LocalDate.of(birthYear, 1, 1));

        assertEquals(30, patient.getAgeInYears());
    }
}
