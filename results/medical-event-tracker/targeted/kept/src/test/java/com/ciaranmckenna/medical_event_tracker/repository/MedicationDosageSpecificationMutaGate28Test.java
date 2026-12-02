package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MedicationDosageSpecificationMutaGate28Test {

    private static Object objectMethod(Object proxy, Method method, Object[] args) {
        switch (method.getName()) {
            case "equals":
                return proxy == args[0];
            case "hashCode":
                return System.identityHashCode(proxy);
            case "toString":
                return "proxy";
            default:
                return null;
        }
    }

    private static boolean isObjectMethod(Method method) {
        return method.getDeclaringClass() == Object.class;
    }

    @SuppressWarnings("unchecked")
    @Test
    void hasSchedulesReturnsInPredicateForNonEmptySchedules() {
        Predicate sentinel = (Predicate) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{Predicate.class},
                (proxy, method, args) -> objectMethod(proxy, method, args));

        List<String> requestedPathNames = new ArrayList<>();
        List<Object> inArguments = new ArrayList<>();

        InvocationHandler pathHandler = (proxy, method, args) -> {
            if (isObjectMethod(method)) {
                return objectMethod(proxy, method, args);
            }
            if (method.getName().equals("in")) {
                inArguments.add(args[0]);
                return sentinel;
            }
            return null;
        };
        Path<Object> path = (Path<Object>) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{Path.class},
                pathHandler);

        InvocationHandler rootHandler = (proxy, method, args) -> {
            if (isObjectMethod(method)) {
                return objectMethod(proxy, method, args);
            }
            if (method.getName().equals("get")) {
                requestedPathNames.add(String.valueOf(args[0]));
                return path;
            }
            return null;
        };
        Root<MedicationDosage> root = (Root<MedicationDosage>) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{Root.class},
                rootHandler);

        CriteriaBuilder cb = (CriteriaBuilder) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{CriteriaBuilder.class},
                (proxy, method, args) -> objectMethod(proxy, method, args));

        List<DosageSchedule> schedules = List.of(DosageSchedule.AM, DosageSchedule.PM);

        Predicate result = MedicationDosageSpecification.hasSchedules(schedules)
                .toPredicate(root, null, cb);

        assertNotNull(result);
        assertSame(sentinel, result);
        assertEquals(List.of("schedule"), requestedPathNames);
        assertEquals(1, inArguments.size());
        assertEquals(schedules, new ArrayList<>((Collection<?>) inArguments.get(0)));
    }
}
