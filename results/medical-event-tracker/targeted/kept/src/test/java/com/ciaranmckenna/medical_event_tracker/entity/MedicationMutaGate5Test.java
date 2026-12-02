package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationMutaGate5Test {

    private static void setId(Medication medication, UUID id) throws Exception {
        Field field = Medication.class.getDeclaredField("id");
        field.setAccessible(true);
        field.set(medication, id);
    }

    @Test
    void equals_returnsTrueForDifferentInstancesWithSameId() throws Exception {
        UUID sharedId = UUID.randomUUID();

        Medication first = new Medication("Paracetamol", Medication.MedicationType.TABLET);
        Medication second = new Medication("Ibuprofen", Medication.MedicationType.CAPSULE);
        setId(first, sharedId);
        setId(second, sharedId);

        assertTrue(first.equals(second));
        assertTrue(second.equals(first));
        assertEquals(first.hashCode(), second.hashCode());

        Medication third = new Medication("Paracetamol", Medication.MedicationType.TABLET);
        setId(third, UUID.randomUUID());
        assertNotEquals(first, third);
    }
}
