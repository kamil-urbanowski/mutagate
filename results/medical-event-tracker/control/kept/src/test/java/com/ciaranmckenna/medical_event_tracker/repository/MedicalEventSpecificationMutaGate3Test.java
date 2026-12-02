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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class MedicalEventSpecificationMutaGate3Test {

    @Test
    @SuppressWarnings("unchecked")
    void containsText_lowercasesPatternWithoutTrimming_andBlankReturnsConjunction() {
        Root<MedicalEvent> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Path<String> titlePath = mock(Path.class);
        Path<String> descPath = mock(Path.class);
        Expression<String> lowerTitle = mock(Expression.class);
        Expression<String> lowerDesc = mock(Expression.class);
        Predicate titlePred = mock(Predicate.class);
        Predicate descPred = mock(Predicate.class);
        Predicate orPred = mock(Predicate.class);
        Predicate conjunction = mock(Predicate.class);

        when(root.<String>get("title")).thenReturn(titlePath);
        when(root.<String>get("description")).thenReturn(descPath);
        when(cb.lower(titlePath)).thenReturn(lowerTitle);
        when(cb.lower(descPath)).thenReturn(lowerDesc);
        when(cb.like(lowerTitle, "%  head  %")).thenReturn(titlePred);
        when(cb.like(lowerDesc, "%  head  %")).thenReturn(descPred);
        when(cb.or(titlePred, descPred)).thenReturn(orPred);
        when(cb.conjunction()).thenReturn(conjunction);

        // Non-blank text: lowercased, surrounding whitespace preserved in pattern
        Predicate result = MedicalEventSpecification.containsText("  HeAd  ")
                .toPredicate(root, query, cb);

        assertThat(result).isSameAs(orPred);
        verify(cb).like(lowerTitle, "%  head  %");
        verify(cb).like(lowerDesc, "%  head  %");
        verify(cb).or(titlePred, descPred);

        // Whitespace-only text: conjunction, no field access
        Root<MedicalEvent> root2 = mock(Root.class);
        CriteriaBuilder cb2 = mock(CriteriaBuilder.class);
        Predicate conjunction2 = mock(Predicate.class);
        when(cb2.conjunction()).thenReturn(conjunction2);

        Specification<MedicalEvent> blankSpec = MedicalEventSpecification.containsText("   \t ");
        Predicate blankResult = blankSpec.toPredicate(root2, query, cb2);

        assertThat(blankResult).isSameAs(conjunction2);
        verifyNoInteractions(root2);
        verify(cb2).conjunction();
    }
}
