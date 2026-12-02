package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationMutaGate16Test {

    @Test
    void getName_returnsNameSetViaConstructor() {
        Medication medication = new Medication("Paracetamol", Medication.MedicationType.TABLET);

        assertEquals("Paracetamol", medication.getName());
    }
}
