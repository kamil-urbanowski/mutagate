package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMutaGate7Test {

    private static void setId(Patient patient, UUID id) throws Exception {
        Field field = Patient.class.getDeclaredField("id");
        field.setAccessible(true);
        field.set(patient, id);
    }

    @Test
    void equals_comparesById() throws Exception {
        Patient first = new Patient("John", "Doe", LocalDate.of(1990, 1, 1), Patient.Gender.MALE, null);
        Patient second = new Patient("John", "Doe", LocalDate.of(1990, 1, 1), Patient.Gender.MALE, null);
        Patient third = new Patient("Jane", "Smith", LocalDate.of(1985, 6, 15), Patient.Gender.FEMALE, null);

        UUID sharedId = UUID.randomUUID();
        setId(first, sharedId);
        setId(second, sharedId);
        setId(third, UUID.randomUUID());

        assertTrue(first.equals(second));
        assertEquals(first.hashCode(), second.hashCode());
        assertFalse(first.equals(third));
        assertFalse(third.equals(first));
    }
}
