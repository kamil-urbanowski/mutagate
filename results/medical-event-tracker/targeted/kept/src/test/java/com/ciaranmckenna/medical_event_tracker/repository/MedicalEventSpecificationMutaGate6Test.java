package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class MedicalEventSpecificationMutaGate6Test {

    @Test
    @SuppressWarnings("unchecked")
    void containsText_blankReturnsConjunction_andNonBlankBuildsOrOfLikes() {
        // Blank / null / whitespace-only text -> conjunction, no like predicates
        for (String blank : new String[] {null, "", "   "}) {
            Root<MedicalEvent> root = mock(Root.class);
            CriteriaQuery<?> query = mock(CriteriaQuery.class);
            CriteriaBuilder cb = mock(CriteriaBuilder.class);
            Predicate conjunction = mock(Predicate.class);
            doReturn(conjunction).when(cb).conjunction();

            Predicate result = MedicalEventSpecification.containsText(blank)
                    .toPredicate(root, query, cb);

            assertSame(conjunction, result);
            verify(cb, never()).like(any(Expression.class), anyString());
            verify(cb, never()).or(any(Predicate.class), any(Predicate.class));
        }

        // Non-blank text -> OR of title/description like predicates, not conjunction
        Root<MedicalEvent> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Path<String> titlePath = mock(Path.class);
        Path<String> descPath = mock(Path.class);
        Expression<String> lowerTitle = mock(Expression.class);
        Expression<String> lowerDesc = mock(Expression.class);
        Predicate titlePredicate = mock(Predicate.class);
        Predicate descPredicate = mock(Predicate.class);
        Predicate orPredicate = mock(Predicate.class);
        Predicate conjunction = mock(Predicate.class);

        doReturn(titlePath).when(root).get("title");
        doReturn(descPath).when(root).get("description");
        doReturn(lowerTitle).when(cb).lower(titlePath);
        doReturn(lowerDesc).when(cb).lower(descPath);
        doReturn(titlePredicate).when(cb).like(lowerTitle, "%head%");
        doReturn(descPredicate).when(cb).like(lowerDesc, "%head%");
        doReturn(orPredicate).when(cb).or(titlePredicate, descPredicate);
        doReturn(conjunction).when(cb).conjunction();

        Predicate result = MedicalEventSpecification.containsText("HEAD")
                .toPredicate(root, query, cb);

        assertSame(orPredicate, result);
        verify(cb, never()).conjunction();
    }
}
