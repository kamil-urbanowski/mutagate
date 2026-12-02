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

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

class MedicalEventSpecificationMutaGate9Test {

    @Test
    @SuppressWarnings("unchecked")
    void containsText_returnsOrOfTitleAndDescriptionPredicates() {
        Root<MedicalEvent> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Path<String> titlePath = mock(Path.class);
        Path<String> descriptionPath = mock(Path.class);
        Expression<String> lowerTitle = mock(Expression.class);
        Expression<String> lowerDescription = mock(Expression.class);
        Predicate titleLike = mock(Predicate.class);
        Predicate descriptionLike = mock(Predicate.class);
        Predicate orPredicate = mock(Predicate.class);

        doReturn(titlePath).when(root).get("title");
        doReturn(descriptionPath).when(root).get("description");
        doReturn(lowerTitle).when(cb).lower(titlePath);
        doReturn(lowerDescription).when(cb).lower(descriptionPath);
        doReturn(titleLike).when(cb).like(lowerTitle, "%headache%");
        doReturn(descriptionLike).when(cb).like(lowerDescription, "%headache%");
        doReturn(orPredicate).when(cb).or(titleLike, descriptionLike);

        Specification<MedicalEvent> spec = MedicalEventSpecification.containsText("Headache");
        Predicate result = spec.toPredicate(root, query, cb);

        assertSame(orPredicate, result);
    }
}
