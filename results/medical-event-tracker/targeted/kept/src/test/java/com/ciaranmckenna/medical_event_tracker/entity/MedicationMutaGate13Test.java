package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationMutaGate13Test {

    @Test
    void getGenericName_returnsValueSetAndNullByDefault() {
        Medication medication = new Medication("Tylenol", Medication.MedicationType.TABLET);
        assertNull(medication.getGenericName());

        medication.setGenericName("Paracetamol");
        assertEquals("Paracetamol", medication.getGenericName());
    }
}
