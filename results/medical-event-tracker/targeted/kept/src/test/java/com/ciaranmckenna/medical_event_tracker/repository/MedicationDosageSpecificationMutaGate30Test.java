package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationDosageSpecificationMutaGate30Test {

    @Test
    @SuppressWarnings("unchecked")
    void isAdministeredWithNullReturnsConjunctionPredicate() {
        Predicate conjunction = (Predicate) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{Predicate.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("toString")) {
                        return "conjunction";
                    }
                    if (method.getName().equals("hashCode")) {
                        return System.identityHashCode(proxy);
                    }
                    if (method.getName().equals("equals")) {
                        return proxy == args[0];
                    }
                    return null;
                });

        CriteriaBuilder cb = (CriteriaBuilder) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{CriteriaBuilder.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("conjunction")) {
                        return conjunction;
                    }
                    if (method.getName().equals("toString")) {
                        return "cb";
                    }
                    if (method.getName().equals("hashCode")) {
                        return System.identityHashCode(proxy);
                    }
                    if (method.getName().equals("equals")) {
                        return proxy == args[0];
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        Root<MedicationDosage> root = (Root<MedicationDosage>) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{Root.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("toString")) {
                        return "root";
                    }
                    if (method.getName().equals("hashCode")) {
                        return System.identityHashCode(proxy);
                    }
                    if (method.getName().equals("equals")) {
                        return proxy == args[0];
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        Specification<MedicationDosage> spec = MedicationDosageSpecification.isAdministered(null);

        Predicate result = spec.toPredicate(root, null, cb);

        assertNotNull(result);
        assertSame(conjunction, result);
    }
}
