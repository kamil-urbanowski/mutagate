package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicalEventMutaGate4Test {

    @Test
    void equals_edgeCases() {
        // Reflexive
        MedicalEvent a = new MedicalEvent();
        assertTrue(a.equals(a));

        // Two events with null ids are equal
        MedicalEvent b = new MedicalEvent();
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // Null id vs non-null id: not equal, in both directions
        MedicalEvent withId = new MedicalEvent();
        withId.setId(UUID.randomUUID());
        assertFalse(a.equals(withId));
        assertFalse(withId.equals(a));

        // Null and different types
        assertFalse(withId.equals(null));
        assertFalse(withId.equals("not an event"));
        assertFalse(withId.equals(withId.getId()));

        // Same id but a subclass: getClass() differs, so not equal
        UUID id = UUID.randomUUID();
        MedicalEvent base = new MedicalEvent();
        base.setId(id);
        MedicalEvent sub = new MedicalEvent() { };
        sub.setId(id);
        assertNotEquals(base, sub);
        assertNotEquals(sub, base);

        // Same id, all other fields different: still equal
        MedicalEvent x = new MedicalEvent();
        x.setId(id);
        x.setTitle("First");
        x.setPatientId(UUID.randomUUID());
        x.setSeverity(MedicalEventSeverity.MILD);
        x.setCategory(MedicalEventCategory.SYMPTOM);
        x.setWeightKg(new BigDecimal("70.00"));
        MedicalEvent y = new MedicalEvent();
        y.setId(id);
        y.setTitle("Second");
        y.setPatientId(UUID.randomUUID());
        y.setSeverity(MedicalEventSeverity.CRITICAL);
        y.setCategory(MedicalEventCategory.EMERGENCY);
        y.setWeightKg(new BigDecimal("90.00"));
        assertTrue(x.equals(y));
        assertTrue(y.equals(x));
        assertEquals(x.hashCode(), y.hashCode());
    }
}
