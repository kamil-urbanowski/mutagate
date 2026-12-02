package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicalEvent;
import com.ciaranmckenna.medical_event_tracker.entity.MedicalEventCategory;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;

class MedicalEventSpecificationMutaGate15Test {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void hasCategories_withCategories_returnsInPredicateFromCategoryPath() {
        List<MedicalEventCategory> categories =
                List.of(MedicalEventCategory.SYMPTOM, MedicalEventCategory.TEST);

        Root<MedicalEvent> root = Mockito.mock(Root.class);
        CriteriaQuery<?> query = Mockito.mock(CriteriaQuery.class);
        CriteriaBuilder criteriaBuilder = Mockito.mock(CriteriaBuilder.class);
        Path categoryPath = Mockito.mock(Path.class);
        Predicate inPredicate = Mockito.mock(Predicate.class);

        Mockito.doReturn(categoryPath).when(root).get("category");
        Mockito.doReturn(inPredicate).when(categoryPath).in(categories);

        Specification<MedicalEvent> specification = MedicalEventSpecification.hasCategories(categories);
        Predicate result = specification.toPredicate(root, query, criteriaBuilder);

        assertSame(inPredicate, result);
    }
}
