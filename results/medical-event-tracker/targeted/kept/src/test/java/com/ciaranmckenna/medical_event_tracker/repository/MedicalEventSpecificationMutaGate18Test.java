package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertSame;

class MedicalEventSpecificationMutaGate18Test {

    @Test
    @SuppressWarnings("unchecked")
    void hasDateRangeReturnsPredicateProducedByCriteriaBuilderAnd() {
        Predicate expected = Mockito.mock(Predicate.class);

        CriteriaBuilder criteriaBuilder = Mockito.mock(CriteriaBuilder.class,
                invocation -> "and".equals(invocation.getMethod().getName()) ? expected : null);
        Root<MedicalEvent> root = Mockito.mock(Root.class);
        CriteriaQuery<?> query = Mockito.mock(CriteriaQuery.class);

        Specification<MedicalEvent> specification = MedicalEventSpecification.hasDateRange(
                LocalDateTime.of(2024, 1, 1, 0, 0),
                LocalDateTime.of(2024, 12, 31, 23, 59));

        Predicate result = specification.toPredicate(root, query, criteriaBuilder);

        assertSame(expected, result);
    }
}
