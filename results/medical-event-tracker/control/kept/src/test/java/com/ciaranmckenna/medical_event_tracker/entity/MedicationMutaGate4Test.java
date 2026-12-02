package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MedicationMutaGate4Test {

    @Test
    void constructorSetsNameTypeAndActiveAndLeavesOtherFieldsDefault() {
        Medication medication = new Medication("Ibuprofen", Medication.MedicationType.TABLET);

        assertEquals("Ibuprofen", medication.getName());
        assertEquals(Medication.MedicationType.TABLET, medication.getType());
        assertTrue(medication.isActive());

        assertNull(medication.getId());
        assertNull(medication.getGenericName());
        assertNull(medication.getStrength());
        assertNull(medication.getUnit());
        assertNull(medication.getManufacturer());
        assertNull(medication.getDescription());
        assertNull(medication.getCreatedAt());
        assertNull(medication.getUpdatedAt());
        assertNull(medication.getVersion());

        assertNotNull(medication.getPatientMedications());
        assertTrue(medication.getPatientMedications().isEmpty());

        assertEquals("Ibuprofen", medication.getFullName());
        assertEquals(
                "Medication{id=null, name='Ibuprofen', type=TABLET, strength=null, unit='null', active=true}",
                medication.toString());
    }
}
