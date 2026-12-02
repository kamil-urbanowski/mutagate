package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageMutaGate4Test {

    static class SubDosage extends MedicationDosage {
    }

    @SuppressWarnings({"EqualsWithItself", "ConstantConditions", "SimplifiableAssertion"})
    @Test
    void equals_coversReflexiveNullTypeAndIdEdgeCases() {
        UUID id = UUID.randomUUID();

        MedicationDosage a = new MedicationDosage();
        a.setId(id);
        a.setPatientId(UUID.randomUUID());
        a.setDosageAmount(new BigDecimal("1.0"));
        a.setDosageUnit("mg");
        a.setSchedule(DosageSchedule.AM);
        a.setAdministrationTime(LocalDateTime.now().minusHours(1));

        // reflexive
        assertTrue(a.equals(a));

        // null and different type
        assertFalse(a.equals(null));
        assertFalse(a.equals("not a dosage"));
        assertFalse(a.equals(id));

        // same id, entirely different other fields -> equal, symmetric, same hash
        MedicationDosage b = new MedicationDosage(
                UUID.randomUUID(), UUID.randomUUID(), LocalDateTime.now().minusDays(3),
                new BigDecimal("99.5"), "ml", DosageSchedule.PM, true, "other notes");
        b.setId(id);
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // same id but subclass instance -> not equal in either direction
        SubDosage sub = new SubDosage();
        sub.setId(id);
        assertFalse(a.equals(sub));
        assertFalse(sub.equals(a));

        // one null id vs non-null id -> not equal in either direction
        MedicationDosage noId = new MedicationDosage();
        assertFalse(noId.equals(a));
        assertFalse(a.equals(noId));

        // both null ids -> equal (Objects.equals semantics), even with differing fields
        MedicationDosage noId2 = new MedicationDosage();
        noId2.setNotes("different");
        assertTrue(noId.equals(noId2));
        assertTrue(noId2.equals(noId));
        assertEquals(noId.hashCode(), noId2.hashCode());
    }
}
