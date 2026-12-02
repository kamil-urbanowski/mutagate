package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationDosageSpecificationMutaGate31Test {

    @Test
    @SuppressWarnings("unchecked")
    void isAdministeredReturnsEqualPredicateFromCriteriaBuilder() {
        ClassLoader cl = getClass().getClassLoader();
        Predicate equalPredicate = (Predicate) Proxy.newProxyInstance(
                cl, new Class<?>[]{Predicate.class}, (p, m, a) -> defaultFor(p, m.getName(), a));
        Predicate conjunctionPredicate = (Predicate) Proxy.newProxyInstance(
                cl, new Class<?>[]{Predicate.class}, (p, m, a) -> defaultFor(p, m.getName(), a));
        Path<Object> path = (Path<Object>) Proxy.newProxyInstance(
                cl, new Class<?>[]{Path.class}, (p, m, a) -> defaultFor(p, m.getName(), a));

        Root<MedicationDosage> root = (Root<MedicationDosage>) Proxy.newProxyInstance(
                cl, new Class<?>[]{Root.class}, (p, m, a) -> {
                    if (m.getName().equals("get")) {
                        return path;
                    }
                    return defaultFor(p, m.getName(), a);
                });

        CriteriaBuilder cb = (CriteriaBuilder) Proxy.newProxyInstance(
                cl, new Class<?>[]{CriteriaBuilder.class}, (p, m, a) -> {
                    if (m.getName().equals("equal")) {
                        return equalPredicate;
                    }
                    if (m.getName().equals("conjunction")) {
                        return conjunctionPredicate;
                    }
                    return defaultFor(p, m.getName(), a);
                });

        Specification<MedicationDosage> spec = MedicationDosageSpecification.isAdministered(Boolean.TRUE);
        Predicate result = spec.toPredicate(root, null, cb);

        assertNotNull(result);
        assertSame(equalPredicate, result);
    }

    private static Object defaultFor(Object proxy, String name, Object[] args) {
        switch (name) {
            case "hashCode":
                return System.identityHashCode(proxy);
            case "equals":
                return proxy == args[0];
            case "toString":
                return "proxy";
            default:
                return null;
        }
    }
}
