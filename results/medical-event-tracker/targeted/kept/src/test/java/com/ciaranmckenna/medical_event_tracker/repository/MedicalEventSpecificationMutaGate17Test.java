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

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class MedicalEventSpecificationMutaGate17Test {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void hasDateRange_appliesEndDateOnlyWhenPresent() {
        LocalDateTime endDate = LocalDateTime.of(2024, 5, 10, 12, 0);

        // Case 1: endDate present, startDate absent -> upper bound predicate must be added
        Root<MedicalEvent> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Path<Object> path = mock(Path.class);
        Predicate lePredicate = mock(Predicate.class);
        Predicate andResult = mock(Predicate.class);

        doReturn(path).when(root).get("eventTime");
        doReturn(lePredicate).when(cb).lessThanOrEqualTo(any(Expression.class), eq(endDate));
        doReturn(andResult).when(cb).and(lePredicate);

        Predicate result = MedicalEventSpecification.hasDateRange(null, endDate)
                .toPredicate(root, query, cb);

        assertSame(andResult, result);
        verify(cb).lessThanOrEqualTo(any(Expression.class), eq(endDate));
        verify(cb, never()).greaterThanOrEqualTo(any(Expression.class), any(LocalDateTime.class));

        // Case 2: endDate absent -> no upper bound predicate
        Root<MedicalEvent> root2 = mock(Root.class);
        CriteriaQuery<?> query2 = mock(CriteriaQuery.class);
        CriteriaBuilder cb2 = mock(CriteriaBuilder.class);
        Path<Object> path2 = mock(Path.class);
        doReturn(path2).when(root2).get("eventTime");

        MedicalEventSpecification.hasDateRange(null, null).toPredicate(root2, query2, cb2);

        verify(cb2, never()).lessThanOrEqualTo(any(Expression.class), any(LocalDateTime.class));
    }
}
