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
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

class MedicalEventSpecificationMutaGate12Test {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void hasCategories_returnsConjunctionForNullOrEmpty_andInPredicateOtherwise() {
        Root<MedicalEvent> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder criteriaBuilder = mock(CriteriaBuilder.class);
        Path<Object> categoryPath = mock(Path.class);

        Predicate conjunction = mock(Predicate.class);
        Predicate inPredicate = mock(Predicate.class);

        List<MedicalEventCategory> categories =
                List.of(MedicalEventCategory.SYMPTOM, MedicalEventCategory.TEST);

        doReturn(conjunction).when(criteriaBuilder).conjunction();
        doReturn(categoryPath).when(root).get("category");
        doReturn(inPredicate).when(categoryPath).in(categories);

        Predicate forNull = MedicalEventSpecification.hasCategories(null)
                .toPredicate(root, query, criteriaBuilder);
        Predicate forEmpty = MedicalEventSpecification.hasCategories(new ArrayList<>())
                .toPredicate(root, query, criteriaBuilder);
        Predicate forValues = MedicalEventSpecification.hasCategories(categories)
                .toPredicate(root, query, criteriaBuilder);

        assertSame(conjunction, forNull);
        assertSame(conjunction, forEmpty);
        assertSame(inPredicate, forValues);
    }
}
