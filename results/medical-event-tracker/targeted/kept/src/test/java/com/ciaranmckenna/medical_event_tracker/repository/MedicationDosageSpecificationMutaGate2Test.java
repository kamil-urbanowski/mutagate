package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class MedicationDosageSpecificationMutaGate2Test {

    @Test
    void hasDateRangeReturnsNonNullSpecification() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 31, 23, 59);

        Specification<MedicationDosage> bothBounds = MedicationDosageSpecification.hasDateRange(start, end);
        Specification<MedicationDosage> noBounds = MedicationDosageSpecification.hasDateRange(null, null);

        assertNotNull(bothBounds);
        assertNotNull(noBounds);
    }
}
