package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MedicalEventSpecificationMutaGate19Test {

    @Test
    @SuppressWarnings("unchecked")
    void hasMedicationIds_returnsConjunctionForNullOrEmpty_andInPredicateForNonEmpty() {
        Root<MedicalEvent> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Path<Object> path = mock(Path.class);
        Predicate conjunction = mock(Predicate.class);
        Predicate inPredicate = mock(Predicate.class);

        List<UUID> ids = List.of(UUID.randomUUID(), UUID.randomUUID());

        when(cb.conjunction()).thenReturn(conjunction);
        when(root.<Object>get("medicationId")).thenReturn(path);
        when(path.in(ids)).thenReturn(inPredicate);

        // null list -> conjunction, no attribute access
        Predicate nullResult = MedicalEventSpecification.hasMedicationIds(null)
                .toPredicate(root, query, cb);
        assertSame(conjunction, nullResult);
        verify(root, never()).get(anyString());

        // empty list -> conjunction, no attribute access
        Predicate emptyResult = MedicalEventSpecification.hasMedicationIds(new ArrayList<>())
                .toPredicate(root, query, cb);
        assertSame(conjunction, emptyResult);
        verify(root, never()).get(anyString());

        // non-empty list -> in predicate on medicationId
        Predicate nonEmptyResult = MedicalEventSpecification.hasMedicationIds(ids)
                .toPredicate(root, query, cb);
        assertSame(inPredicate, nonEmptyResult);
        verify(root).get("medicationId");
    }
}
