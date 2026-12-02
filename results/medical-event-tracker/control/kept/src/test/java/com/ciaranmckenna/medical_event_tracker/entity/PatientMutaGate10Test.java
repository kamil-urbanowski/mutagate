package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PatientMutaGate10Test {

    @Test
    void getGender_reflectsConstructorSetterAndNullStates() {
        Patient defaultPatient = new Patient();
        assertNull(defaultPatient.getGender());

        Patient patient = new Patient("Jane", "Smith", LocalDate.of(1985, 6, 15),
                Patient.Gender.FEMALE, null);
        assertEquals(Patient.Gender.FEMALE, patient.getGender());

        patient.setGender(Patient.Gender.PREFER_NOT_TO_SAY);
        assertEquals(Patient.Gender.PREFER_NOT_TO_SAY, patient.getGender());

        patient.setGender(Patient.Gender.OTHER);
        assertEquals(Patient.Gender.OTHER, patient.getGender());

        patient.setGender(null);
        assertNull(patient.getGender());
    }
}
