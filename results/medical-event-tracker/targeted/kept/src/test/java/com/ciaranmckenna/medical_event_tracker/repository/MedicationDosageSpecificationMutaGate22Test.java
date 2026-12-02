package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationDosageSpecificationMutaGate22Test {

    private static Object objectMethod(Object proxy, String name, Object[] args) {
        switch (name) {
            case "hashCode":
                return System.identityHashCode(proxy);
            case "equals":
                return proxy == args[0];
            case "toString":
                return "stub@" + System.identityHashCode(proxy);
            default:
                return null;
        }
    }

    @SuppressWarnings("unchecked")
    @Test
    void hasMedicationIdsReturnsConjunctionWhenIdsNullOrEmpty() {
        InvocationHandler predicateHandler = (proxy, method, args) ->
                objectMethod(proxy, method.getName(), args);
        Predicate conjunction = (Predicate) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{Predicate.class}, predicateHandler);

        CriteriaBuilder cb = (CriteriaBuilder) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{CriteriaBuilder.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("conjunction")) {
                        return conjunction;
                    }
                    return objectMethod(proxy, method.getName(), args);
                });

        Root<MedicationDosage> root = (Root<MedicationDosage>) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{Root.class},
                (proxy, method, args) -> objectMethod(proxy, method.getName(), args));

        CriteriaQuery<?> query = (CriteriaQuery<?>) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{CriteriaQuery.class},
                (proxy, method, args) -> objectMethod(proxy, method.getName(), args));

        Specification<MedicationDosage> nullSpec = MedicationDosageSpecification.hasMedicationIds(null);
        assertSame(conjunction, nullSpec.toPredicate(root, query, cb));

        Specification<MedicationDosage> emptySpec =
                MedicationDosageSpecification.hasMedicationIds(new ArrayList<UUID>());
        assertSame(conjunction, emptySpec.toPredicate(root, query, cb));

        List<UUID> unused = List.of();
        assertSame(conjunction,
                MedicationDosageSpecification.hasMedicationIds(unused).toPredicate(root, query, cb));
    }
}
