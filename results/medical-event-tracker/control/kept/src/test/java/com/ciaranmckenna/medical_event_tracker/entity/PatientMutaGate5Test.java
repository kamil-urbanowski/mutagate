package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PatientMutaGate5Test {

    private static void setId(Patient patient, UUID id) throws Exception {
        Field field = Patient.class.getDeclaredField("id");
        field.setAccessible(true);
        field.set(patient, id);
    }

    @Test
    void hashCode_isDerivedOnlyFromId() throws Exception {
        Patient unsaved = new Patient();
        assertEquals(31, unsaved.hashCode());

        UUID id = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

        Patient first = new Patient("John", "Doe", LocalDate.of(1990, 1, 1), Patient.Gender.MALE, null);
        Patient second = new Patient("Jane", "Smith", LocalDate.of(1985, 6, 15), Patient.Gender.FEMALE, null);
        setId(first, id);
        setId(second, id);

        int expected = 31 + id.hashCode();
        assertEquals(expected, first.hashCode());
        assertEquals(expected, second.hashCode());

        first.setFirstName("Changed");
        first.setActive(false);
        assertEquals(expected, first.hashCode());
    }
}
