package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class MedicalEventSpecificationMutaGate2Test {

    @Test
    @SuppressWarnings("unchecked")
    void hasDateRange_combinesOnlyProvidedBoundsOnEventTime() {
        Root<MedicalEvent> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Path<LocalDateTime> eventTimePath = mock(Path.class);
        Predicate gePredicate = mock(Predicate.class);
        Predicate lePredicate = mock(Predicate.class);
        Predicate bothResult = mock(Predicate.class);
        Predicate startOnlyResult = mock(Predicate.class);
        Predicate endOnlyResult = mock(Predicate.class);
        Predicate noneResult = mock(Predicate.class);

        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 8, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 31, 18, 30);

        doReturn(eventTimePath).when(root).get("eventTime");
        doReturn(gePredicate).when(cb).greaterThanOrEqualTo(eventTimePath, start);
        doReturn(lePredicate).when(cb).lessThanOrEqualTo(eventTimePath, end);
        doReturn(bothResult).when(cb).and(new Predicate[]{gePredicate, lePredicate});
        doReturn(startOnlyResult).when(cb).and(new Predicate[]{gePredicate});
        doReturn(endOnlyResult).when(cb).and(new Predicate[]{lePredicate});
        doReturn(noneResult).when(cb).and(new Predicate[0]);

        // Both bounds: start predicate first, end predicate second
        Predicate both = MedicalEventSpecification.hasDateRange(start, end)
                .toPredicate(root, query, cb);
        assertSame(bothResult, both);

        // Only start bound
        Predicate startOnly = MedicalEventSpecification.hasDateRange(start, null)
                .toPredicate(root, query, cb);
        assertSame(startOnlyResult, startOnly);

        // Only end bound
        Predicate endOnly = MedicalEventSpecification.hasDateRange(null, end)
                .toPredicate(root, query, cb);
        assertSame(endOnlyResult, endOnly);

        // No bounds: and() with no predicates
        Predicate none = MedicalEventSpecification.hasDateRange(null, null)
                .toPredicate(root, query, cb);
        assertSame(noneResult, none);

        // Comparisons were only ever made for the dates supplied in each case
        verify(cb, org.mockito.Mockito.times(2)).greaterThanOrEqualTo(eventTimePath, start);
        verify(cb, org.mockito.Mockito.times(2)).lessThanOrEqualTo(eventTimePath, end);
        verify(cb, never()).or(new Predicate[0]);
    }
}
