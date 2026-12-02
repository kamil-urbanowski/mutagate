package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationMutaGate3Test {

    static class SubMedication extends Medication {
    }

    private static void setId(Medication medication, UUID id) throws Exception {
        Field field = Medication.class.getDeclaredField("id");
        field.setAccessible(true);
        field.set(medication, id);
    }

    @Test
    void equals_isBasedOnIdAndExactClass() throws Exception {
        UUID sharedId = UUID.randomUUID();

        Medication a = new Medication("Aspirin", Medication.MedicationType.TABLET);
        Medication b = new Medication("Ibuprofen", Medication.MedicationType.CAPSULE);
        setId(a, sharedId);
        setId(b, sharedId);

        // Same id, different other fields -> equal (and symmetric, consistent hashCode)
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // Different ids, identical other fields -> not equal
        Medication c = new Medication("Aspirin", Medication.MedicationType.TABLET);
        setId(c, UUID.randomUUID());
        assertFalse(a.equals(c));
        assertFalse(c.equals(a));

        // One id null, the other set -> not equal in both directions
        Medication noId = new Medication("Aspirin", Medication.MedicationType.TABLET);
        assertFalse(a.equals(noId));
        assertFalse(noId.equals(a));

        // Both ids null -> equal (Objects.equals(null, null))
        Medication noId2 = new Medication("Other", Medication.MedicationType.PATCH);
        assertTrue(noId.equals(noId2));

        // Same id but a subclass instance -> not equal due to getClass() check
        SubMedication sub = new SubMedication();
        setId(sub, sharedId);
        assertFalse(a.equals(sub));
        assertFalse(sub.equals(a));

        // Null and unrelated types
        assertFalse(a.equals(null));
        assertFalse(a.equals(sharedId));
        assertFalse(a.equals("Aspirin"));

        // Reflexive
        assertTrue(a.equals(a));
        assertTrue(noId.equals(noId));
    }
}
