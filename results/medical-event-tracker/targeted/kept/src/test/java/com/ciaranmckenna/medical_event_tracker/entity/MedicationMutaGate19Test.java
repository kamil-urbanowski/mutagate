package com.ciaranmckenna.medical_event_tracker.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationMutaGate19Test {

    @Test
    void getType_returnsTypeSetViaConstructorAndSetter() {
        Medication medication = new Medication("Paracetamol", Medication.MedicationType.TABLET);
        assertEquals(Medication.MedicationType.TABLET, medication.getType());

        medication.setType(Medication.MedicationType.LIQUID);
        assertEquals(Medication.MedicationType.LIQUID, medication.getType());
    }
}
