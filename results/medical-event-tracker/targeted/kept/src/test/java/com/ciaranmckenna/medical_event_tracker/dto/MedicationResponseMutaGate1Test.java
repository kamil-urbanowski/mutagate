package com.ciaranmckenna.medical_event_tracker.dto;

import com.ciaranmckenna.medical_event_tracker.entity.Medication;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationResponseMutaGate1Test {

    @Test
    void ofMapsMedicationFieldsToResponse() {
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);
        medication.setGenericName("Acetylsalicylic acid");
        medication.setStrength(new BigDecimal("100.50"));
        medication.setUnit("mg");
        medication.setManufacturer("Bayer");
        medication.setDescription("Pain relief");
        medication.setActive(true);

        MedicationResponse response = MedicationResponse.of(medication);

        assertNotNull(response);
        assertEquals(medication.getId(), response.id());
        assertEquals("Aspirin", response.name());
        assertEquals("Acetylsalicylic acid", response.genericName());
        assertEquals(Medication.MedicationType.TABLET, response.type());
        assertEquals(new BigDecimal("100.50"), response.strength());
        assertEquals("mg", response.unit());
        assertEquals("Bayer", response.manufacturer());
        assertEquals("Pain relief", response.description());
        assertTrue(response.active());
        assertEquals(medication.getCreatedAt(), response.createdAt());
        assertEquals(medication.getUpdatedAt(), response.updatedAt());
    }
}
