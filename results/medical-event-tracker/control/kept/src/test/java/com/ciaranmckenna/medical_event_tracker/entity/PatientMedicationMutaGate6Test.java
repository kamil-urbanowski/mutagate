package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PatientMedicationMutaGate6Test {

    private static void setId(PatientMedication pm, UUID id) throws Exception {
        Field f = PatientMedication.class.getDeclaredField("id");
        f.setAccessible(true);
        f.set(pm, id);
    }

    @Test
    void hashCodeDependsOnlyOnId() throws Exception {
        // Null id: Objects.hash((Object) null) == 31
        PatientMedication noId = new PatientMedication();
        assertEquals(31, noId.hashCode());
        assertEquals(Objects.hash((Object) null), noId.hashCode());

        UUID id = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

        PatientMedication first = new PatientMedication();
        setId(first, id);

        PatientMedication second = new PatientMedication(
                null, null, new BigDecimal("5.000"), "mg",
                PatientMedication.Frequency.WEEKLY, LocalDateTime.now().minusDays(1));
        setId(second, id);
        second.setNotes("different notes");
        second.setActive(false);

        int expected = 31 + id.hashCode();
        assertEquals(expected, first.hashCode());
        assertEquals(Objects.hash(id), first.hashCode());

        // Same id, different other fields -> same hash; stable across calls
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals(first.hashCode(), first.hashCode());

        // Changing the id changes the hash to the new expected value
        UUID otherId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        setId(second, otherId);
        assertEquals(31 + otherId.hashCode(), second.hashCode());
    }
}
