package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class MedicationMutaGate7Test {

    private static void setId(Medication medication, UUID id) throws Exception {
        Field field = Medication.class.getDeclaredField("id");
        field.setAccessible(true);
        field.set(medication, id);
    }

    @Test
    void equals_comparesByIdOnly() throws Exception {
        UUID sharedId = UUID.randomUUID();

        Medication first = new Medication("Aspirin", Medication.MedicationType.TABLET);
        Medication second = new Medication("Ibuprofen", Medication.MedicationType.CAPSULE);
        Medication third = new Medication("Aspirin", Medication.MedicationType.TABLET);
        Medication noId = new Medication("Aspirin", Medication.MedicationType.TABLET);

        setId(first, sharedId);
        setId(second, sharedId);
        setId(third, UUID.randomUUID());

        // Same id, different other fields: equal
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());

        // Different ids, same other fields: not equal
        assertNotEquals(first, third);
        assertNotEquals(third, first);

        // One id set, the other null: not equal
        assertNotEquals(first, noId);
        assertNotEquals(noId, first);
    }
}
