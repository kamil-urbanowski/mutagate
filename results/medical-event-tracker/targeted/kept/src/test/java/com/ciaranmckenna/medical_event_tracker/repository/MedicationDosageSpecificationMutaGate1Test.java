package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class MedicationDosageSpecificationMutaGate1Test {

    @Test
    void createSpecificationReturnsNonNullSpecification() {
        // The request is only captured by the lambda and not dereferenced until
        // the specification is applied, so a null request is safe here.
        Specification<MedicationDosage> specification =
                MedicationDosageSpecification.createSpecification(null);

        assertNotNull(specification);
    }
}
