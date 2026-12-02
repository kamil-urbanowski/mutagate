package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MedicalEventSpecificationMutaGate16Test {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void hasDateRange_withOnlyStartDate_addsGreaterThanOrEqualPredicateOnly() {
        Root root = mock(Root.class);
        CriteriaQuery query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Path path = mock(Path.class);
        Predicate startPredicate = mock(Predicate.class);
        Predicate combined = mock(Predicate.class);

        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 10, 0);

        when(root.get("eventTime")).thenReturn(path);
        when(cb.greaterThanOrEqualTo(any(Expression.class), eq(start))).thenReturn(startPredicate);
        when(cb.and(startPredicate)).thenReturn(combined);

        Specification<MedicalEvent> spec = MedicalEventSpecification.hasDateRange(start, null);
        Predicate result = spec.toPredicate(root, query, cb);

        assertThat(result).isSameAs(combined);
        verify(cb).greaterThanOrEqualTo(any(Expression.class), eq(start));
        verify(cb, never()).lessThanOrEqualTo(any(Expression.class), any(LocalDateTime.class));
        verify(cb).and(startPredicate);
    }
}
