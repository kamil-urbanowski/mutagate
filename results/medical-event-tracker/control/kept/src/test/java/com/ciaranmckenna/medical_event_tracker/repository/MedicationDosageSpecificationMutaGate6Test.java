package com.ciaranmckenna.medical_event_tracker.repository;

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
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MedicationDosageSpecificationMutaGate6Test {

    private static Object objectMethod(Object proxy, String name, Object[] args, String label) {
        switch (name) {
            case "toString":
                return label;
            case "hashCode":
                return System.identityHashCode(proxy);
            case "equals":
                return proxy == args[0];
            default:
                return null;
        }
    }

    private static boolean isObjectMethod(String name, int argCount) {
        return (name.equals("toString") && argCount == 0)
                || (name.equals("hashCode") && argCount == 0)
                || (name.equals("equals") && argCount == 1);
    }

    private static Path<?> pathProxy(String attribute) {
        InvocationHandler handler = (proxy, method, args) -> {
            int n = args == null ? 0 : args.length;
            if (isObjectMethod(method.getName(), n)) {
                return objectMethod(proxy, method.getName(), args, "path(" + attribute + ")");
            }
            throw new UnsupportedOperationException(method.getName());
        };
        return (Path<?>) Proxy.newProxyInstance(
                MedicationDosageSpecificationMutaGate6Test.class.getClassLoader(),
                new Class<?>[]{Path.class}, handler);
    }

    private static Predicate predicateProxy(String label) {
        InvocationHandler handler = (proxy, method, args) -> {
            int n = args == null ? 0 : args.length;
            if (isObjectMethod(method.getName(), n)) {
                return objectMethod(proxy, method.getName(), args, label);
            }
            throw new UnsupportedOperationException(method.getName());
        };
        return (Predicate) Proxy.newProxyInstance(
                MedicationDosageSpecificationMutaGate6Test.class.getClassLoader(),
                new Class<?>[]{Predicate.class}, handler);
    }

    @SuppressWarnings("unchecked")
    private static Root<MedicationDosage> rootProxy(List<String> requestedAttributes) {
        InvocationHandler handler = (proxy, method, args) -> {
            int n = args == null ? 0 : args.length;
            if (isObjectMethod(method.getName(), n)) {
                return objectMethod(proxy, method.getName(), args, "root");
            }
            if (method.getName().equals("get") && n == 1 && args[0] instanceof String) {
                requestedAttributes.add((String) args[0]);
                return pathProxy((String) args[0]);
            }
            throw new UnsupportedOperationException(method.getName());
        };
        return (Root<MedicationDosage>) Proxy.newProxyInstance(
                MedicationDosageSpecificationMutaGate6Test.class.getClassLoader(),
                new Class<?>[]{Root.class}, handler);
    }

    private static CriteriaBuilder builderProxy(List<String> calls) {
        InvocationHandler handler = (proxy, method, args) -> {
            int n = args == null ? 0 : args.length;
            String name = method.getName();
            if (isObjectMethod(name, n)) {
                return objectMethod(proxy, name, args, "cb");
            }
            String label;
            if (name.equals("and")) {
                List<Object> parts = new ArrayList<>();
                for (Object a : args) {
                    if (a instanceof Object[]) {
                        parts.addAll(Arrays.asList((Object[]) a));
                    } else {
                        parts.add(a);
                    }
                }
                label = "and" + parts;
            } else {
                label = name + Arrays.asList(args);
            }
            calls.add(name);
            return predicateProxy(label);
        };
        return (CriteriaBuilder) Proxy.newProxyInstance(
                MedicationDosageSpecificationMutaGate6Test.class.getClassLoader(),
                new Class<?>[]{CriteriaBuilder.class}, handler);
    }

    @Test
    void isMissedCombinesNotAdministeredAndStrictlyBeforeCutoffWithAnd() {
        LocalDateTime cutoff = LocalDateTime.of(2025, 3, 15, 10, 30);
        List<String> requestedAttributes = new ArrayList<>();
        List<String> builderCalls = new ArrayList<>();

        Specification<MedicationDosage> spec = MedicationDosageSpecification.isMissed(cutoff);
        Predicate result = spec.toPredicate(rootProxy(requestedAttributes), null, builderProxy(builderCalls));

        assertNotNull(result);
        assertEquals(List.of("administered", "administrationTime"), requestedAttributes);
        assertEquals(List.of("equal", "lessThan", "and"), builderCalls);
        assertEquals(
                "and[equal[path(administered), false], lessThan[path(administrationTime), " + cutoff + "]]",
                result.toString());
    }
}
