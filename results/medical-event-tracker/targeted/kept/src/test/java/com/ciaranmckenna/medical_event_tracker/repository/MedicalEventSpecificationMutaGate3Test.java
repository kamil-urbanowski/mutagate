package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class MedicalEventSpecificationMutaGate3Test {

    @Test
    @SuppressWarnings("unchecked")
    void hasDateRange_returnsSpecificationProducingCombinedPredicate() {
        Predicate combined = mock(Predicate.class);

        CriteriaBuilder criteriaBuilder = mock(CriteriaBuilder.class, invocation ->
                "and".equals(invocation.getMethod().getName()) ? combined : null);
        Root<MedicalEvent> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);

        Specification<MedicalEvent> spec = MedicalEventSpecification.hasDateRange(
                LocalDateTime.of(2024, 1, 1, 0, 0),
                LocalDateTime.of(2024, 12, 31, 23, 59));

        assertThat(spec).isNotNull();
        assertThat(spec.toPredicate(root, query, criteriaBuilder)).isSameAs(combined);
    }
}
