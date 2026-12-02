package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class MedicationDosageSpecificationMutaGate5Test {

    @Test
    void hasSchedulesReturnsNonNullSpecification() {
        Specification<MedicationDosage> withSchedules =
                MedicationDosageSpecification.hasSchedules(List.of(DosageSchedule.AM, DosageSchedule.PM));
        Specification<MedicationDosage> withNull =
                MedicationDosageSpecification.hasSchedules(null);
        Specification<MedicationDosage> withEmpty =
                MedicationDosageSpecification.hasSchedules(List.of());

        assertNotNull(withSchedules, "specification for a non-empty schedule list must not be null");
        assertNotNull(withNull, "specification for a null schedule list must not be null");
        assertNotNull(withEmpty, "specification for an empty schedule list must not be null");
    }
}
