package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationMutaGate25Test {

    @Test
    void setDescription_storesValueOverwritesAndAcceptsNullWithoutAffectingOtherFields() {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);
        medication.setGenericName("Acetylsalicylic acid");
        medication.setUnit("mg");
        medication.setManufacturer("Bayer");

        assertNull(medication.getDescription());

        String first = "Pain reliever";
        medication.setDescription(first);
        assertSame(first, medication.getDescription());

        medication.setDescription("Anti-inflammatory");
        assertEquals("Anti-inflammatory", medication.getDescription());

        medication.setDescription("");
        assertEquals("", medication.getDescription());

        medication.setDescription(null);
        assertNull(medication.getDescription());

        assertEquals("Aspirin", medication.getName());
        assertEquals(Medication.MedicationType.TABLET, medication.getType());
        assertEquals("Acetylsalicylic acid", medication.getGenericName());
        assertEquals("mg", medication.getUnit());
        assertEquals("Bayer", medication.getManufacturer());
    }
}
