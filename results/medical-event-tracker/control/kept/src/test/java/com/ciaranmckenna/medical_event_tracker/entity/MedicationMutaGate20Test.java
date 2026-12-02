package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationMutaGate20Test {

    @Test
    void setGenericName_storesValueOverwritesAndAcceptsNull_withoutAffectingOtherFields() {
        Medication medication = new Medication("Panadol", Medication.MedicationType.TABLET);
        assertNull(medication.getGenericName());

        medication.setGenericName("Paracetamol");
        assertEquals("Paracetamol", medication.getGenericName());

        medication.setGenericName("Acetaminophen");
        assertEquals("Acetaminophen", medication.getGenericName());

        assertEquals("Panadol", medication.getName());
        assertEquals(Medication.MedicationType.TABLET, medication.getType());

        medication.setGenericName(null);
        assertNull(medication.getGenericName());
        assertEquals("Panadol", medication.getName());
    }
}
