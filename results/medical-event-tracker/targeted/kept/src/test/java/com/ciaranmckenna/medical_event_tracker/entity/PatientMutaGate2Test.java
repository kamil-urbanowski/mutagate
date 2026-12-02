package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMutaGate2Test {

    private static void setId(Patient patient, UUID id) throws Exception {
        Field field = Patient.class.getDeclaredField("id");
        field.setAccessible(true);
        field.set(patient, id);
    }

    @Test
    void equals_handlesNullClassAndIdComparison() throws Exception {
        UUID sharedId = UUID.randomUUID();

        Patient first = new Patient();
        Patient second = new Patient();
        setId(first, sharedId);
        setId(second, sharedId);

        Patient other = new Patient();
        setId(other, UUID.randomUUID());

        // Distinct instances of the same class with the same id are equal
        assertTrue(first.equals(second));
        assertTrue(second.equals(first));
        assertEquals(first.hashCode(), second.hashCode());

        // Same class but different id
        assertFalse(first.equals(other));

        // Null is never equal
        assertFalse(first.equals(null));

        // Different class is never equal
        assertFalse(first.equals("not a patient"));
        assertFalse(first.equals(sharedId));
    }
}
