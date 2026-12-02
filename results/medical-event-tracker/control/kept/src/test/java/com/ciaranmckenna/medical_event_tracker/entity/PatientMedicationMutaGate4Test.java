package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMedicationMutaGate4Test {

    private static void setId(PatientMedication pm, UUID id) throws Exception {
        Field f = PatientMedication.class.getDeclaredField("id");
        f.setAccessible(true);
        f.set(pm, id);
    }

    private static class SubPatientMedication extends PatientMedication {
    }

    @Test
    void equalsIsBasedOnIdAndExactClass() throws Exception {
        UUID id = UUID.randomUUID();

        PatientMedication a = new PatientMedication();
        PatientMedication b = new PatientMedication(null, null, new BigDecimal("5.000"), "mg",
                PatientMedication.Frequency.WEEKLY, LocalDateTime.now().minusDays(1));
        b.setNotes("different notes");
        b.setActive(false);
        setId(a, id);
        setId(b, id);

        // same id, different other fields -> equal, symmetric, consistent hash
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // reflexive
        assertTrue(a.equals(a));

        // different ids
        PatientMedication c = new PatientMedication();
        setId(c, UUID.randomUUID());
        assertFalse(a.equals(c));
        assertFalse(c.equals(a));

        // one id null, other not
        PatientMedication nullId = new PatientMedication();
        assertFalse(nullId.equals(a));
        assertFalse(a.equals(nullId));

        // both ids null -> equal
        PatientMedication nullId2 = new PatientMedication();
        assertTrue(nullId.equals(nullId2));

        // null and different type
        assertFalse(a.equals(null));
        assertFalse(a.equals(id));
        assertFalse(a.equals("not a medication"));

        // subclass with same id is not equal (getClass check)
        SubPatientMedication sub = new SubPatientMedication();
        setId(sub, id);
        assertFalse(a.equals(sub));
        assertFalse(sub.equals(a));
    }
}
