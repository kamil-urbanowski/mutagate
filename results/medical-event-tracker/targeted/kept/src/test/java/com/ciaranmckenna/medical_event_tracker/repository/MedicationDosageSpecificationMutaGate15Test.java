package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationDosageSearchRequest;
import com.ciaranmckenna.medical_event_tracker.entity.MedicationDosage;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSpecificationMutaGate15Test {

    private static final class Call {
        final String name;
        final Object[] args;

        Call(String name, Object[] args) {
            this.name = name;
            this.args = args;
        }
    }

    private static Object objectMethod(Object proxy, String name, Object[] args) {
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

    private static Predicate newPredicate() {
        InvocationHandler h = (proxy, method, args) -> objectMethod(proxy, method.getName(), args);
        return (Predicate) Proxy.newProxyInstance(
                MedicationDosageSpecificationMutaGate15Test.class.getClassLoader(),
                new Class<?>[]{Predicate.class}, h);
    }

    private static Path<?> newPath() {
        InvocationHandler[] holder = new InvocationHandler[1];
        holder[0] = (proxy, method, args) -> {
            String name = method.getName();
            if (name.equals("get")) {
                return newPath();
            }
            if (method.getReturnType() == Predicate.class) {
                return newPredicate();
            }
            return objectMethod(proxy, name, args);
        };
        return (Path<?>) Proxy.newProxyInstance(
                MedicationDosageSpecificationMutaGate15Test.class.getClassLoader(),
                new Class<?>[]{Path.class}, holder[0]);
    }

    @SuppressWarnings("unchecked")
    @Test
    void endDateAddsLessThanOrEqualPredicateOnlyWhenPresent() {
        List<Call> calls = new ArrayList<>();

        InvocationHandler cbHandler = (proxy, method, args) -> {
            calls.add(new Call(method.getName(), args));
            if (method.getReturnType() == Predicate.class) {
                return newPredicate();
            }
            return objectMethod(proxy, method.getName(), args);
        };
        CriteriaBuilder cb = (CriteriaBuilder) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{CriteriaBuilder.class}, cbHandler);

        InvocationHandler rootHandler = (proxy, method, args) -> {
            if (method.getName().equals("get")) {
                return newPath();
            }
            return objectMethod(proxy, method.getName(), args);
        };
        Root<MedicationDosage> root = (Root<MedicationDosage>) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{Root.class}, rootHandler);

        LocalDateTime endDate = LocalDateTime.of(2024, 5, 20, 10, 30);
        MedicationDosageSearchRequest request = new MedicationDosageSearchRequest(
                UUID.randomUUID(), null, null, null, null, endDate,
                0, 10, "administrationTime", "ASC");

        Specification<MedicationDosage> spec = MedicationDosageSpecification.createSpecification(request);
        spec.toPredicate(root, null, cb);

        long lessCalls = calls.stream().filter(c -> c.name.equals("lessThanOrEqualTo")).count();
        assertEquals(1, lessCalls);
        Call less = calls.stream().filter(c -> c.name.equals("lessThanOrEqualTo")).findFirst().get();
        assertEquals(endDate, less.args[1]);

        long greaterCalls = calls.stream().filter(c -> c.name.equals("greaterThanOrEqualTo")).count();
        assertEquals(0, greaterCalls);

        // Without an end date, no lessThanOrEqualTo predicate should be added.
        calls.clear();
        MedicationDosageSearchRequest noEnd = new MedicationDosageSearchRequest(
                UUID.randomUUID(), null, null, null, null, null,
                0, 10, "administrationTime", "ASC");
        MedicationDosageSpecification.createSpecification(noEnd).toPredicate(root, null, cb);
        assertTrue(calls.stream().noneMatch(c -> c.name.equals("lessThanOrEqualTo")));
    }
}
