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
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSpecificationMutaGate10Test {

    private static Object objectMethod(Object proxy, Method method, Object[] args) {
        switch (method.getName()) {
            case "equals":
                return proxy == args[0];
            case "hashCode":
                return System.identityHashCode(proxy);
            default:
                return "proxy";
        }
    }

    private static Predicate predicateProxy() {
        InvocationHandler handler = (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                return objectMethod(proxy, method, args);
            }
            return null;
        };
        return (Predicate) Proxy.newProxyInstance(
                MedicationDosageSpecificationMutaGate10Test.class.getClassLoader(),
                new Class<?>[]{Predicate.class}, handler);
    }

    @SuppressWarnings("unchecked")
    private static Path<Object> pathProxy(String name, Map<String, Object> inCalls) {
        InvocationHandler handler = (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                return objectMethod(proxy, method, args);
            }
            if (method.getName().equals("in")) {
                inCalls.put(name, args[0]);
                return predicateProxy();
            }
            return null;
        };
        return (Path<Object>) Proxy.newProxyInstance(
                MedicationDosageSpecificationMutaGate10Test.class.getClassLoader(),
                new Class<?>[]{Path.class}, handler);
    }

    @SuppressWarnings("unchecked")
    private static Root<MedicationDosage> rootProxy(Map<String, Object> inCalls) {
        InvocationHandler handler = (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                return objectMethod(proxy, method, args);
            }
            if (method.getName().equals("get")) {
                return pathProxy((String) args[0], inCalls);
            }
            return null;
        };
        return (Root<MedicationDosage>) Proxy.newProxyInstance(
                MedicationDosageSpecificationMutaGate10Test.class.getClassLoader(),
                new Class<?>[]{Root.class}, handler);
    }

    private static CriteriaBuilder builderProxy() {
        InvocationHandler handler = (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                return objectMethod(proxy, method, args);
            }
            String n = method.getName();
            if (n.equals("equal") || n.equals("and") || n.equals("conjunction")) {
                return predicateProxy();
            }
            return null;
        };
        return (CriteriaBuilder) Proxy.newProxyInstance(
                MedicationDosageSpecificationMutaGate10Test.class.getClassLoader(),
                new Class<?>[]{CriteriaBuilder.class}, handler);
    }

    private static Map<String, Object> run(List<UUID> medicationIds) {
        MedicationDosageSearchRequest request = new MedicationDosageSearchRequest(
                UUID.randomUUID(), medicationIds, null, null, null, null,
                null, null, null, null);
        Map<String, Object> inCalls = new HashMap<>();
        Specification<MedicationDosage> spec =
                MedicationDosageSpecification.createSpecification(request);
        spec.toPredicate(rootProxy(inCalls), null, builderProxy());
        return inCalls;
    }

    @Test
    void medicationFilterIsAppliedOnlyWhenMedicationIdsNonEmpty() {
        List<UUID> ids = List.of(UUID.randomUUID(), UUID.randomUUID());

        Map<String, Object> withIds = run(ids);
        assertTrue(withIds.containsKey("medicationId"));
        assertEquals(ids, withIds.get("medicationId"));

        assertFalse(run(List.of()).containsKey("medicationId"));
        assertFalse(run(null).containsKey("medicationId"));
    }
}
