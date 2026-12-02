package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class MedicationDosageSpecificationMutaGate3Test {

    @Test
    void hasMedicationIdsReturnsNonNullSpecification() {
        Specification<MedicationDosage> withIds =
                MedicationDosageSpecification.hasMedicationIds(List.of(UUID.randomUUID()));
        Specification<MedicationDosage> withNull =
                MedicationDosageSpecification.hasMedicationIds(null);
        Specification<MedicationDosage> withEmpty =
                MedicationDosageSpecification.hasMedicationIds(List.of());

        assertNotNull(withIds);
        assertNotNull(withNull);
        assertNotNull(withEmpty);
    }
}
