package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MedicalEventSpecificationMutaGate21Test {

    @Test
    @SuppressWarnings("unchecked")
    void hasMedicationIds_returnsConjunctionForNullOrEmptyList() {
        Root<MedicalEvent> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder criteriaBuilder = mock(CriteriaBuilder.class);
        Predicate conjunction = mock(Predicate.class);
        when(criteriaBuilder.conjunction()).thenReturn(conjunction);

        Specification<MedicalEvent> nullSpec = MedicalEventSpecification.hasMedicationIds(null);
        Predicate nullResult = nullSpec.toPredicate(root, query, criteriaBuilder);
        assertNotNull(nullResult);
        assertSame(conjunction, nullResult);

        Specification<MedicalEvent> emptySpec =
                MedicalEventSpecification.hasMedicationIds(new ArrayList<UUID>());
        Predicate emptyResult = emptySpec.toPredicate(root, query, criteriaBuilder);
        assertNotNull(emptyResult);
        assertSame(conjunction, emptyResult);
    }
}
