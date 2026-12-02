package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationDosageSpecificationMutaGate21Test {

    private static Object objectMethod(Object proxy, Method method, Object[] args) {
        switch (method.getName()) {
            case "equals":
                return proxy == args[0];
            case "hashCode":
                return System.identityHashCode(proxy);
            case "toString":
                return "marker";
            default:
                return null;
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(
                MedicationDosageSpecificationMutaGate21Test.class.getClassLoader(),
                new Class<?>[]{type},
                handler);
    }

    @Test
    void hasMedicationIdsHandlesNullEmptyAndNonEmptyLists() {
        Predicate conjunction = proxy(Predicate.class,
                (p, m, a) -> objectMethod(p, m, a));
        Predicate inPredicate = proxy(Predicate.class,
                (p, m, a) -> objectMethod(p, m, a));

        List<String> getCalls = new ArrayList<>();
        List<Object> inArgs = new ArrayList<>();

        Path<?> path = proxy(Path.class, (p, m, a) -> {
            if (m.getDeclaringClass() == Object.class) {
                return objectMethod(p, m, a);
            }
            if (m.getName().equals("in") && a != null && a.length == 1
                    && a[0] instanceof Collection) {
                inArgs.add(a[0]);
                return inPredicate;
            }
            return null;
        });

        Root<MedicationDosage> root = proxy(Root.class, (p, m, a) -> {
            if (m.getDeclaringClass() == Object.class) {
                return objectMethod(p, m, a);
            }
            if (m.getName().equals("get") && a != null && a.length == 1) {
                getCalls.add(String.valueOf(a[0]));
                return path;
            }
            return null;
        });

        CriteriaBuilder cb = proxy(CriteriaBuilder.class, (p, m, a) -> {
            if (m.getDeclaringClass() == Object.class) {
                return objectMethod(p, m, a);
            }
            if (m.getName().equals("conjunction")) {
                return conjunction;
            }
            return null;
        });

        // null list -> conjunction, no attribute access
        Predicate nullResult = MedicationDosageSpecification.hasMedicationIds(null)
                .toPredicate(root, null, cb);
        assertSame(conjunction, nullResult);

        // empty list -> conjunction, no attribute access
        Predicate emptyResult = MedicationDosageSpecification.hasMedicationIds(new ArrayList<>())
                .toPredicate(root, null, cb);
        assertSame(conjunction, emptyResult);
        assertEquals(0, getCalls.size());

        // non-empty list -> IN predicate on medicationId
        List<UUID> ids = List.of(UUID.randomUUID(), UUID.randomUUID());
        Predicate result = MedicationDosageSpecification.hasMedicationIds(ids)
                .toPredicate(root, null, cb);
        assertSame(inPredicate, result);
        assertEquals(List.of("medicationId"), getCalls);
        assertEquals(1, inArgs.size());
        assertSame(ids, inArgs.get(0));
    }
}
