package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.Medication;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class MedicationResponseMutaGate1Test {

    @Test
    void ofMapsEveryFieldFromMedication() {
        Medication medication = new Medication("Brand", Medication.MedicationType.CAPSULE);
        medication.setGenericName("GenericName");
        medication.setStrength(new BigDecimal("12.5"));
        medication.setUnit("mg");
        medication.setManufacturer("ACME Pharma");
        medication.setDescription("Some description");
        medication.setActive(false);

        MedicationResponse response = MedicationResponse.of(medication);

        assertEquals(medication.getId(), response.id());
        assertEquals("Brand", response.name());
        assertEquals("GenericName", response.genericName());
        assertEquals(Medication.MedicationType.CAPSULE, response.type());
        assertEquals(new BigDecimal("12.5"), response.strength());
        assertEquals("mg", response.unit());
        assertEquals("ACME Pharma", response.manufacturer());
        assertEquals("Some description", response.description());
        assertFalse(response.active());
        assertEquals(medication.getCreatedAt(), response.createdAt());
        assertEquals(medication.getUpdatedAt(), response.updatedAt());
    }
}
