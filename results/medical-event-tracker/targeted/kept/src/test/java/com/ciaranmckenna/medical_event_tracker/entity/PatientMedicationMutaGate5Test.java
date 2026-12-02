package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMedicationMutaGate5Test {

    private static void setId(PatientMedication pm, UUID id) throws Exception {
        Field f = PatientMedication.class.getDeclaredField("id");
        f.setAccessible(true);
        f.set(pm, id);
    }

    @Test
    void equalsComparesById() throws Exception {
        UUID id = UUID.randomUUID();
        PatientMedication a = new PatientMedication();
        PatientMedication b = new PatientMedication();
        setId(a, id);
        setId(b, id);

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        PatientMedication c = new PatientMedication();
        setId(c, UUID.randomUUID());
        assertNotEquals(a, c);

        PatientMedication n1 = new PatientMedication();
        PatientMedication n2 = new PatientMedication();
        assertTrue(n1.equals(n2));
    }
}
