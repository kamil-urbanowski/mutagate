package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Objects;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class MedicationMutaGate23Test {

    @Test
    void hashCodeIsDerivedFromIdAndIsNotZero() throws Exception {
        UUID id = new UUID(0L, 0L);
        Medication medication = new Medication("Aspirin", Medication.MedicationType.TABLET);

        Field idField = Medication.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(medication, id);

        assertEquals(Objects.hash(id), medication.hashCode());
        assertEquals(31, medication.hashCode());
        assertNotEquals(0, medication.hashCode());
    }
}
