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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSpecificationMutaGate7Test {

    private static final class Call {
        final String name;
        final Object[] args;

        Call(String name, Object[] args) {
            this.name = name;
            this.args = args;
        }
    }

    private static final class PathHandler implements InvocationHandler {
        final String attribute;

        PathHandler(String attribute) {
            this.attribute = attribute;
        }

        @Override
        public Object invoke(Object proxy, java.lang.reflect.Method method, Object[] args) {
            switch (method.getName()) {
                case "toString":
                    return "Path(" + attribute + ")";
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == args[0];
                default:
                    return null;
            }
        }
    }

    private static final class PredicateHandler implements InvocationHandler {
        @Override
        public Object invoke(Object proxy, java.lang.reflect.Method method, Object[] args) {
            switch (method.getName()) {
                case "toString":
                    return "Predicate";
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == args[0];
                default:
                    return null;
            }
        }
    }

    private static Object plain(Class<?> type, InvocationHandler handler) {
        return Proxy.newProxyInstance(
                MedicationDosageSpecificationMutaGate7Test.class.getClassLoader(),
                new Class<?>[] {type},
                handler);
    }

    @Test
    @SuppressWarnings("unchecked")
    void isUpcomingCombinesNotAdministeredWithBetweenOnAdministrationTime() {
        LocalDateTime from = LocalDateTime.of(2025, 3, 1, 8, 0);
        LocalDateTime to = LocalDateTime.of(2025, 3, 2, 20, 30);

        Map<Object, Call> calls = new IdentityHashMap<>();
        List<String> order = new ArrayList<>();

        InvocationHandler cbHandler = (proxy, method, args) -> {
            String name = method.getName();
            if (name.equals("toString")) {
                return "CriteriaBuilder";
            }
            if (name.equals("hashCode")) {
                return System.identityHashCode(proxy);
            }
            if (name.equals("equals")) {
                return proxy == args[0];
            }
            if (name.equals("equal") || name.equals("between") || name.equals("and")) {
                Object predicate = plain(Predicate.class, new PredicateHandler());
                calls.put(predicate, new Call(name, args));
                order.add(name);
                return predicate;
            }
            return null;
        };

        InvocationHandler rootHandler = (proxy, method, args) -> {
            String name = method.getName();
            if (name.equals("get") && args != null && args.length == 1 && args[0] instanceof String) {
                return plain(Path.class, new PathHandler((String) args[0]));
            }
            if (name.equals("toString")) {
                return "Root";
            }
            if (name.equals("hashCode")) {
                return System.identityHashCode(proxy);
            }
            if (name.equals("equals")) {
                return proxy == args[0];
            }
            return null;
        };

        Root<MedicationDosage> root = (Root<MedicationDosage>) plain(Root.class, rootHandler);
        CriteriaQuery<?> query = (CriteriaQuery<?>) plain(CriteriaQuery.class, (p, m, a) -> null);
        CriteriaBuilder cb = (CriteriaBuilder) plain(CriteriaBuilder.class, cbHandler);

        Specification<MedicationDosage> spec = MedicationDosageSpecification.isUpcoming(from, to);
        Predicate result = spec.toPredicate(root, query, cb);

        assertNotNull(result);
        Call top = calls.get(result);
        assertNotNull(top);
        assertEquals("and", top.name);
        assertEquals(List.of("equal", "between", "and"), order);

        // Flatten the arguments of "and" (either two predicates or a varargs array)
        List<Object> andOperands = new ArrayList<>();
        for (Object arg : top.args) {
            if (arg instanceof Object[]) {
                for (Object o : (Object[]) arg) {
                    andOperands.add(o);
                }
            } else {
                andOperands.add(arg);
            }
        }
        assertEquals(2, andOperands.size());

        Call first = calls.get(andOperands.get(0));
        Call second = calls.get(andOperands.get(1));
        assertNotNull(first);
        assertNotNull(second);

        assertEquals("equal", first.name);
        assertEquals("Path(administered)", first.args[0].toString());
        assertEquals(Boolean.FALSE, first.args[1]);

        assertEquals("between", second.name);
        assertEquals(3, second.args.length);
        assertEquals("Path(administrationTime)", second.args[0].toString());
        assertSame(from, second.args[1]);
        assertSame(to, second.args[2]);
        assertTrue(second.args[1] != second.args[2]);
    }
}
