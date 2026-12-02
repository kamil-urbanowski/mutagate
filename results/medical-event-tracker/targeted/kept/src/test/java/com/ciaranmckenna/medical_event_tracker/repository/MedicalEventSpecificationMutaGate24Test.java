package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MedicalEventSpecificationMutaGate24Test {

    @Test
    @SuppressWarnings("unchecked")
    void hasSeverities_returnsConjunctionWhenNullOrEmpty_andInPredicateOtherwise() {
        Root<MedicalEvent> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Predicate conjunction = mock(Predicate.class);
        Predicate inPredicate = mock(Predicate.class);
        Path<Object> severityPath = mock(Path.class);

        when(cb.conjunction()).thenReturn(conjunction);
        when(root.<Object>get("severity")).thenReturn(severityPath);

        List<MedicalEventSeverity> severities =
                List.of(MedicalEventSeverity.SEVERE, MedicalEventSeverity.CRITICAL);
        when(severityPath.in(severities)).thenReturn(inPredicate);

        // Null list -> conjunction, no attribute access
        Predicate nullResult = MedicalEventSpecification.hasSeverities(null)
                .toPredicate(root, query, cb);
        assertSame(conjunction, nullResult);
        verify(root, never()).get(anyString());

        // Empty list -> conjunction, no attribute access
        Predicate emptyResult = MedicalEventSpecification.hasSeverities(List.of())
                .toPredicate(root, query, cb);
        assertSame(conjunction, emptyResult);
        verify(root, never()).get(anyString());

        // Non-empty list -> "in" predicate on severity
        Predicate result = MedicalEventSpecification.hasSeverities(severities)
                .toPredicate(root, query, cb);
        assertSame(inPredicate, result);
        verify(root).get("severity");
    }
}
