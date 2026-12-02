package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientMutaGate6Test {

    @Test
    void getId_returnsNullUntilAssignedAndThenReturnsAssignedValue() throws Exception {
        Patient defaultPatient = new Patient();
        Patient createdPatient = new Patient("John", "Doe", LocalDate.of(1990, 1, 1),
                Patient.Gender.MALE, new User());

        assertNull(defaultPatient.getId());
        assertNull(createdPatient.getId());

        Field idField = Patient.class.getDeclaredField("id");
        idField.setAccessible(true);

        UUID firstId = UUID.randomUUID();
        idField.set(createdPatient, firstId);
        assertSame(firstId, createdPatient.getId());
        assertNull(defaultPatient.getId());

        UUID secondId = UUID.randomUUID();
        idField.set(createdPatient, secondId);
        assertSame(secondId, createdPatient.getId());
        assertNotEquals(firstId, createdPatient.getId());

        idField.set(defaultPatient, secondId);
        assertEquals(createdPatient.getId(), defaultPatient.getId());
        assertEquals(createdPatient, defaultPatient);
    }
}
