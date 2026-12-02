package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PatientMutaGate8Test {

    @Test
    void getAgeInYears_isCurrentYearMinusBirthYear() {
        int currentYear = LocalDate.now().getYear();
        Patient patient = new Patient();
        patient.setDateOfBirth(LocalDate.of(currentYear - 30, 1, 1));

        assertEquals(30, patient.getAgeInYears());
    }
}
