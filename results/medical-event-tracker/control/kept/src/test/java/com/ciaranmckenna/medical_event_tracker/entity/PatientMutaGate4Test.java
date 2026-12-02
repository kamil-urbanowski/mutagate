package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMutaGate4Test {

    private static void setId(Patient patient, UUID id) throws Exception {
        Field field = Patient.class.getDeclaredField("id");
        field.setAccessible(true);
        field.set(patient, id);
    }

    @Test
    void equals_isBasedOnIdOnlyAndRespectsNullAndClass() throws Exception {
        Patient a = new Patient("John", "Doe", LocalDate.of(1990, 1, 1), Patient.Gender.MALE, null);
        Patient b = new Patient("Jane", "Smith", LocalDate.of(1985, 6, 15), Patient.Gender.FEMALE, null);

        // Reflexive, null and different type
        assertTrue(a.equals(a));
        assertFalse(a.equals(null));
        assertFalse(a.equals("John Doe"));

        // Both ids null: equal despite different field values
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // One id null, other set: not equal in either direction
        UUID id = UUID.randomUUID();
        setId(a, id);
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));

        // Same id with different other fields: equal
        setId(b, id);
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // Different ids: not equal
        setId(b, UUID.randomUUID());
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));

        // Same id but different runtime class: not equal
        Patient subclassed = new Patient("John", "Doe", LocalDate.of(1990, 1, 1), Patient.Gender.MALE, null) { };
        setId(subclassed, id);
        assertFalse(a.equals(subclassed));
        assertFalse(subclassed.equals(a));
    }
}
