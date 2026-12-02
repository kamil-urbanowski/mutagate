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

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MedicalEventSpecificationMutaGate4Test {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void hasCategories_usesConjunctionForNullOrEmpty_andInPredicateOtherwise() {
        Root<MedicalEvent> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Path categoryPath = mock(Path.class);
        Predicate conjunction = mock(Predicate.class);
        Predicate inPredicate = mock(Predicate.class);

        when(cb.conjunction()).thenReturn(conjunction);
        when(root.get("category")).thenReturn(categoryPath);

        List<MedicalEventCategory> categories =
                List.of(MedicalEventCategory.SYMPTOM, MedicalEventCategory.EMERGENCY);
        when(categoryPath.in(categories)).thenReturn(inPredicate);

        // null list -> conjunction, no attribute access
        Predicate nullResult = MedicalEventSpecification.hasCategories(null)
                .toPredicate(root, query, cb);
        assertSame(conjunction, nullResult);
        verify(root, never()).get("category");

        // empty list -> conjunction, no attribute access
        Predicate emptyResult = MedicalEventSpecification.hasCategories(new ArrayList<>())
                .toPredicate(root, query, cb);
        assertSame(conjunction, emptyResult);
        verify(root, never()).get("category");

        // non-empty list -> IN predicate on "category"
        Specification<MedicalEvent> spec = MedicalEventSpecification.hasCategories(categories);
        Predicate result = spec.toPredicate(root, query, cb);
        assertSame(inPredicate, result);
        verify(root).get("category");
        verify(categoryPath).in(categories);
        // conjunction was used exactly twice: once for null, once for empty
        verify(cb, times(2)).conjunction();
    }
}
