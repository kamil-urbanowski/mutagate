package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationDosageSpecificationMutaGate20Test {

    private final Predicate conjunctionMarker = marker(Predicate.class, "conjunction");
    private final Predicate inMarker = marker(Predicate.class, "in");
    private final List<String> calls = new ArrayList<>();
    private final List<Object> inArgs = new ArrayList<>();

    @SuppressWarnings("unchecked")
    private static <T> T marker(Class<T> type, String name) {
        InvocationHandler h = (proxy, method, args) -> {
            switch (method.getName()) {
                case "toString":
                    return name;
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == args[0];
                default:
                    return null;
            }
        };
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, h);
    }

    @SuppressWarnings("unchecked")
    private Path<Object> pathProxy() {
        InvocationHandler h = (proxy, method, args) -> {
            switch (method.getName()) {
                case "in":
                    calls.add("in");
                    inArgs.add(args[0]);
                    return inMarker;
                case "toString":
                    return "path";
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == args[0];
                default:
                    return null;
            }
        };
        return (Path<Object>) Proxy.newProxyInstance(
                Path.class.getClassLoader(), new Class<?>[] {Path.class}, h);
    }

    @SuppressWarnings("unchecked")
    private Root<MedicationDosage> rootProxy() {
        Path<Object> path = pathProxy();
        InvocationHandler h = (proxy, method, args) -> {
            switch (method.getName()) {
                case "get":
                    calls.add("get:" + args[0]);
                    return path;
                case "toString":
                    return "root";
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == args[0];
                default:
                    return null;
            }
        };
        return (Root<MedicationDosage>) Proxy.newProxyInstance(
                Root.class.getClassLoader(), new Class<?>[] {Root.class}, h);
    }

    private CriteriaBuilder cbProxy() {
        InvocationHandler h = (proxy, method, args) -> {
            switch (method.getName()) {
                case "conjunction":
                    calls.add("conjunction");
                    return conjunctionMarker;
                case "toString":
                    return "cb";
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == args[0];
                default:
                    return null;
            }
        };
        return (CriteriaBuilder) Proxy.newProxyInstance(
                CriteriaBuilder.class.getClassLoader(), new Class<?>[] {CriteriaBuilder.class}, h);
    }

    private Predicate run(List<UUID> ids) {
        calls.clear();
        inArgs.clear();
        Specification<MedicationDosage> spec = MedicationDosageSpecification.hasMedicationIds(ids);
        return spec.toPredicate(rootProxy(), (CriteriaQuery<?>) null, cbProxy());
    }

    @Test
    void hasMedicationIdsReturnsConjunctionOnlyWhenListNullOrEmpty() {
        assertSame(conjunctionMarker, run(null));
        assertEquals(List.of("conjunction"), calls);

        assertSame(conjunctionMarker, run(new ArrayList<>()));
        assertEquals(List.of("conjunction"), calls);

        List<UUID> ids = List.of(UUID.randomUUID(), UUID.randomUUID());
        assertSame(inMarker, run(ids));
        assertEquals(List.of("get:medicationId", "in"), calls);
        assertEquals(1, inArgs.size());
        assertSame(ids, inArgs.get(0));
    }
}
