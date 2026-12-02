package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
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
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MedicalEventSpecificationMutaGate13Test {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void hasCategories_returnsConjunctionWhenNullOrEmpty_andInPredicateOtherwise() {
        Root<MedicalEvent> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Predicate conjunction = mock(Predicate.class);
        Predicate inPredicate = mock(Predicate.class);
        Path path = mock(Path.class);

        when(cb.conjunction()).thenReturn(conjunction);
        doReturn(path).when(root).get("category");

        List<MedicalEventCategory> categories = List.of(MedicalEventCategory.SYMPTOM);
        when(path.in(categories)).thenReturn(inPredicate);

        // null list -> conjunction, no attribute access
        Predicate nullResult = MedicalEventSpecification.hasCategories(null)
                .toPredicate(root, query, cb);
        assertSame(conjunction, nullResult);
        verify(root, never()).get(anyString());

        // empty list -> conjunction, no attribute access
        Predicate emptyResult = MedicalEventSpecification.hasCategories(List.of())
                .toPredicate(root, query, cb);
        assertSame(conjunction, emptyResult);
        verify(root, never()).get(anyString());

        // non-empty list -> in predicate
        Predicate nonEmptyResult = MedicalEventSpecification.hasCategories(categories)
                .toPredicate(root, query, cb);
        assertSame(inPredicate, nonEmptyResult);
        verify(root).get("category");
    }
}
