package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;

class PatientMutaGate17Test {

    @Test
    void getVersion_isNullForNewPatientNotYetPersisted() {
        Patient patient = new Patient();

        assertNull(patient.getVersion());
    }
}
