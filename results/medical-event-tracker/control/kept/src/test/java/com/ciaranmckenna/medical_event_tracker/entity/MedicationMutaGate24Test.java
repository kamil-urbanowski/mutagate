package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MedicationMutaGate24Test {

    @Test
    void setManufacturer_storesValueOverwritesAndAcceptsNull_withoutAffectingOtherFields() {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);
        medication.setGenericName("Acetylsalicylic acid");
        medication.setUnit("mg");
        medication.setDescription("Pain relief");

        assertNull(medication.getManufacturer());

        medication.setManufacturer("Bayer");
        assertEquals("Bayer", medication.getManufacturer());

        medication.setManufacturer("Pfizer");
        assertEquals("Pfizer", medication.getManufacturer());

        assertEquals("Aspirin", medication.getName());
        assertEquals(Medication.MedicationType.TABLET, medication.getType());
        assertEquals("Acetylsalicylic acid", medication.getGenericName());
        assertEquals("mg", medication.getUnit());
        assertEquals("Pain relief", medication.getDescription());

        medication.setManufacturer(null);
        assertNull(medication.getManufacturer());
    }
}
