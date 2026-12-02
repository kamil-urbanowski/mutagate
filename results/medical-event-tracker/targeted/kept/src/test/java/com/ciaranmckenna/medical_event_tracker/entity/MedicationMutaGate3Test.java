package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationMutaGate3Test {

    private static void setId(Medication medication, UUID id) throws Exception {
        Field field = Medication.class.getDeclaredField("id");
        field.setAccessible(true);
        field.set(medication, id);
    }

    @Test
    void equalsHandlesNullClassAndIdComparison() throws Exception {
        UUID sharedId = UUID.randomUUID();

        Medication first = new Medication("Aspirin", Medication.MedicationType.TABLET);
        Medication second = new Medication("Ibuprofen", Medication.MedicationType.CAPSULE);
        setId(first, sharedId);
        setId(second, sharedId);

        // Same class, same id, distinct instances -> equal
        assertTrue(first.equals(second));
        assertTrue(second.equals(first));
        assertEquals(first.hashCode(), second.hashCode());

        // Null -> not equal
        assertFalse(first.equals(null));

        // Different class -> not equal
        assertFalse(first.equals("not a medication"));
        assertFalse(first.equals(new Object()));

        // Same class, different id -> not equal
        Medication third = new Medication("Aspirin", Medication.MedicationType.TABLET);
        setId(third, UUID.randomUUID());
        assertNotEquals(first, third);

        // Subclass with same id -> different class, not equal
        Medication subclassed = new Medication("Aspirin", Medication.MedicationType.TABLET) { };
        setId(subclassed, sharedId);
        assertFalse(first.equals(subclassed));
    }
}
