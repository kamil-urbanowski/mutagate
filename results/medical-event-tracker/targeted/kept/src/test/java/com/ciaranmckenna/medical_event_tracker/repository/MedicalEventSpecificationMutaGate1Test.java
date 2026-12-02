package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class MedicalEventSpecificationMutaGate1Test {

    @Test
    void containsText_returnsNonNullSpecification() {
        Specification<MedicalEvent> withText = MedicalEventSpecification.containsText("headache");
        Specification<MedicalEvent> withNull = MedicalEventSpecification.containsText(null);
        Specification<MedicalEvent> withBlank = MedicalEventSpecification.containsText("   ");

        assertNotNull(withText);
        assertNotNull(withNull);
        assertNotNull(withBlank);
    }
}
