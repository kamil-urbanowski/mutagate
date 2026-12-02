package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class MedicationDosageSpecificationMutaGate8Test {

    @Test
    void isUpcomingReturnsNonNullSpecification() {
        LocalDateTime from = LocalDateTime.of(2026, 1, 1, 8, 0);
        LocalDateTime to = LocalDateTime.of(2026, 1, 1, 20, 0);

        Specification<MedicationDosage> specification =
                MedicationDosageSpecification.isUpcoming(from, to);

        assertNotNull(specification);
    }
}
