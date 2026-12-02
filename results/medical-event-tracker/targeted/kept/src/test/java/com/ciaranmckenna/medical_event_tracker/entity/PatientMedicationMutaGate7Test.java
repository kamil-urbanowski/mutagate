package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMedicationMutaGate7Test {

    private static void setId(PatientMedication pm, UUID id) throws Exception {
        Field f = PatientMedication.class.getDeclaredField("id");
        f.setAccessible(true);
        f.set(pm, id);
    }

    @Test
    void equalsComparesIds() throws Exception {
        UUID sharedId = UUID.randomUUID();

        PatientMedication a = new PatientMedication();
        PatientMedication b = new PatientMedication();
        PatientMedication c = new PatientMedication();
        setId(a, sharedId);
        setId(b, sharedId);
        setId(c, UUID.randomUUID());

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
        assertFalse(a.equals(c));
        assertFalse(c.equals(a));
    }
}
