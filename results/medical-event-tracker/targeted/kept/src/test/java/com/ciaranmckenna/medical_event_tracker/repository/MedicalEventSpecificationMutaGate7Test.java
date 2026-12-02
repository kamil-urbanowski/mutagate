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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MedicalEventSpecificationMutaGate7Test {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void containsText_withNonBlankText_buildsLikePredicatesInsteadOfConjunction() {
        Root<MedicalEvent> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Path titlePath = mock(Path.class);
        Path descriptionPath = mock(Path.class);
        Expression<String> titleLower = mock(Expression.class);
        Expression<String> descriptionLower = mock(Expression.class);
        Predicate titlePredicate = mock(Predicate.class);
        Predicate descriptionPredicate = mock(Predicate.class);
        Predicate orPredicate = mock(Predicate.class);
        Predicate conjunction = mock(Predicate.class);

        doReturn(titlePath).when(root).get("title");
        doReturn(descriptionPath).when(root).get("description");
        doReturn(titleLower).when(cb).lower(titlePath);
        doReturn(descriptionLower).when(cb).lower(descriptionPath);
        when(cb.like(titleLower, "%foo%")).thenReturn(titlePredicate);
        when(cb.like(descriptionLower, "%foo%")).thenReturn(descriptionPredicate);
        when(cb.or(titlePredicate, descriptionPredicate)).thenReturn(orPredicate);
        when(cb.conjunction()).thenReturn(conjunction);

        Predicate result = MedicalEventSpecification.containsText("FoO")
                .toPredicate(root, query, cb);

        assertThat(result).isSameAs(orPredicate);
        verify(cb, never()).conjunction();
        verify(cb).like(titleLower, "%foo%");
        verify(cb).like(descriptionLower, "%foo%");
    }
}
