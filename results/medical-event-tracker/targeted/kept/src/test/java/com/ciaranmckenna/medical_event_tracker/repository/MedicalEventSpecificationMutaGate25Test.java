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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class MedicalEventSpecificationMutaGate25Test {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void hasSeverities_returnsConjunctionForNullAndEmpty_andInPredicateForNonEmpty() {
        Root<MedicalEvent> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Predicate conjunction = mock(Predicate.class);
        Predicate inPredicate = mock(Predicate.class);
        Path path = mock(Path.class);

        when(cb.conjunction()).thenReturn(conjunction);
        when(root.get("severity")).thenReturn(path);

        List<MedicalEventSeverity> severities = List.of(MedicalEventSeverity.SEVERE);
        when(path.in(severities)).thenReturn(inPredicate);

        // non-empty list: must build the IN predicate, not a conjunction
        Predicate result = MedicalEventSpecification.hasSeverities(severities)
                .toPredicate(root, query, cb);
        assertSame(inPredicate, result);
        verify(path).in(severities);

        // empty list: conjunction
        Root<MedicalEvent> root2 = mock(Root.class);
        Predicate emptyResult = MedicalEventSpecification.hasSeverities(List.of())
                .toPredicate(root2, query, cb);
        assertSame(conjunction, emptyResult);
        verifyNoInteractions(root2);

        // null list: conjunction
        Root<MedicalEvent> root3 = mock(Root.class);
        Predicate nullResult = MedicalEventSpecification.hasSeverities(null)
                .toPredicate(root3, query, cb);
        assertSame(conjunction, nullResult);
        verifyNoInteractions(root3);
    }
}
