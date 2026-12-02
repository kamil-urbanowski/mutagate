package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventSeverity;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class MedicalEventSpecificationMutaGate5Test {

    @Test
    @SuppressWarnings("unchecked")
    void hasSeverities_usesInPredicateWhenPopulated_andConjunctionWhenNullOrEmpty() {
        Root<MedicalEvent> root = mock(Root.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Path<Object> severityPath = mock(Path.class);
        Predicate inPredicate = mock(Predicate.class);
        Predicate conjunction = mock(Predicate.class);

        List<MedicalEventSeverity> severities =
                List.of(MedicalEventSeverity.SEVERE, MedicalEventSeverity.CRITICAL);

        doReturn(severityPath).when(root).get("severity");
        doReturn(inPredicate).when(severityPath).in(severities);
        doReturn(conjunction).when(cb).conjunction();

        // Populated list: IN predicate on "severity", no conjunction
        Predicate populated = MedicalEventSpecification.hasSeverities(severities)
                .toPredicate(root, null, cb);
        assertSame(inPredicate, populated);
        verify(root).get("severity");
        verify(severityPath).in(severities);
        verify(cb, never()).conjunction();

        // Null list: conjunction, root untouched further
        Root<MedicalEvent> rootForNull = mock(Root.class);
        Predicate nullResult = MedicalEventSpecification.hasSeverities(null)
                .toPredicate(rootForNull, null, cb);
        assertSame(conjunction, nullResult);
        verifyNoInteractions(rootForNull);

        // Empty list: conjunction, root untouched
        Root<MedicalEvent> rootForEmpty = mock(Root.class);
        Predicate emptyResult = MedicalEventSpecification.hasSeverities(List.of())
                .toPredicate(rootForEmpty, null, cb);
        assertSame(conjunction, emptyResult);
        verifyNoInteractions(rootForEmpty);
    }
}
