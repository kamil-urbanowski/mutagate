package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MedicalEventSpecificationMutaGate14Test {

    @Test
    @SuppressWarnings("unchecked")
    void hasCategories_returnsConjunctionForNullAndEmptyCategories() {
        Root<MedicalEvent> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder criteriaBuilder = mock(CriteriaBuilder.class);
        Predicate conjunction = mock(Predicate.class);
        when(criteriaBuilder.conjunction()).thenReturn(conjunction);

        Specification<MedicalEvent> nullSpec = MedicalEventSpecification.hasCategories(null);
        Specification<MedicalEvent> emptySpec = MedicalEventSpecification.hasCategories(Collections.emptyList());

        assertSame(conjunction, nullSpec.toPredicate(root, query, criteriaBuilder));
        assertSame(conjunction, emptySpec.toPredicate(root, query, criteriaBuilder));
    }
}
