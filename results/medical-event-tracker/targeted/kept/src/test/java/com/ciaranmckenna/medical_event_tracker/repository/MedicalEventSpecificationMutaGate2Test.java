package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MedicalEventSpecificationMutaGate2Test {

    @Test
    @SuppressWarnings("unchecked")
    void hasCategories_returnsNonNullSpecificationProducingConjunctionWhenEmpty() {
        Root<MedicalEvent> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder criteriaBuilder = mock(CriteriaBuilder.class);
        Predicate conjunction = mock(Predicate.class);
        when(criteriaBuilder.conjunction()).thenReturn(conjunction);

        Specification<MedicalEvent> emptySpec = MedicalEventSpecification.hasCategories(List.<MedicalEventCategory>of());
        Specification<MedicalEvent> nullSpec = MedicalEventSpecification.hasCategories(null);

        assertNotNull(emptySpec);
        assertNotNull(nullSpec);
        assertSame(conjunction, emptySpec.toPredicate(root, query, criteriaBuilder));
        assertSame(conjunction, nullSpec.toPredicate(root, query, criteriaBuilder));
    }
}
