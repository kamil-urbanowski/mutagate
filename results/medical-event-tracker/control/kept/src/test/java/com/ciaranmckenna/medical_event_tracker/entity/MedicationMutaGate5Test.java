package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Objects;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class MedicationMutaGate5Test {

    private static void setId(Medication medication, UUID id) throws Exception {
        Field field = Medication.class.getDeclaredField("id");
        field.setAccessible(true);
        field.set(medication, id);
    }

    @Test
    void hashCode_isDerivedFromIdOnly() throws Exception {
        UUID idOne = new UUID(1L, 0L);
        UUID idTwo = new UUID(2L, 0L);

        Medication first = new Medication("Aspirin", Medication.MedicationType.TABLET);
        Medication second = new Medication("Ibuprofen", Medication.MedicationType.LIQUID);
        second.setUnit("mg");
        second.setActive(false);

        // Null id: matches Objects.hash((Object) null) == 31
        assertEquals(Objects.hash((Object) null), first.hashCode());
        assertEquals(31, first.hashCode());

        // Same id, different other fields: same hash, equal to Objects.hash(id)
        setId(first, idOne);
        setId(second, idOne);
        assertEquals(Objects.hash(idOne), first.hashCode());
        assertEquals(first.hashCode(), second.hashCode());

        // Changing other fields does not change the hash
        int before = first.hashCode();
        first.setName("Changed");
        first.setType(Medication.MedicationType.PATCH);
        first.setActive(false);
        assertEquals(before, first.hashCode());

        // Different id: different hash
        setId(second, idTwo);
        assertEquals(Objects.hash(idTwo), second.hashCode());
        assertNotEquals(first.hashCode(), second.hashCode());

        // Stable across repeated calls
        assertEquals(first.hashCode(), first.hashCode());
    }
}
