package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Objects;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class PatientMedicationMutaGate25Test {

    @Test
    void hashCodeIsDerivedFromId() throws Exception {
        PatientMedication withoutId = new PatientMedication();
        assertEquals(Objects.hash((Object) null), withoutId.hashCode());
        assertNotEquals(0, withoutId.hashCode());

        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        PatientMedication withId = new PatientMedication();
        Field idField = PatientMedication.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(withId, uuid);

        assertEquals(Objects.hash(uuid), withId.hashCode());
        assertNotEquals(0, Objects.hash(uuid));
        assertNotEquals(0, withId.hashCode());
    }
}
