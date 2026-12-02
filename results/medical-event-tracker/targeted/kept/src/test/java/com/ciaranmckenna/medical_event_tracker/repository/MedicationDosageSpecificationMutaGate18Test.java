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
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicationDosageSpecificationMutaGate18Test {

    private static final ClassLoader LOADER = MedicationDosageSpecificationMutaGate18Test.class.getClassLoader();

    private static final class Recorder {
        final List<String> calls = new ArrayList<>();
        final List<Object[]> args = new ArrayList<>();
        int andArraySize = -1;
    }

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(LOADER, new Class<?>[] {type}, (p, m, a) -> {
            if (m.getDeclaringClass() == Object.class) {
                switch (m.getName()) {
                    case "equals":
                        return p == a[0];
                    case "hashCode":
                        return System.identityHashCode(p);
                    default:
                        return "proxy";
                }
            }
            return handler.invoke(p, m, a);
        });
    }

    @SuppressWarnings("unchecked")
    private static Predicate runSpec(Specification<MedicationDosage> spec, Recorder rec) {
        Root<MedicationDosage> root = (Root<MedicationDosage>) proxy(Root.class, (p, m, a) -> {
            if (m.getName().equals("get")) {
                return proxy(Path.class, (pp, pm, pa) -> null);
            }
            return null;
        });
        CriteriaBuilder cb = proxy(CriteriaBuilder.class, (p, m, a) -> {
            rec.calls.add(m.getName());
            rec.args.add(a);
            if (m.getName().equals("and") && a != null && a.length == 1 && a[0] instanceof Predicate[]) {
                rec.andArraySize = ((Predicate[]) a[0]).length;
            }
            if (m.getReturnType() == Predicate.class) {
                return proxy(Predicate.class, (pp, pm, pa) -> null);
            }
            return null;
        });
        return spec.toPredicate(root, null, cb);
    }

    @Test
    void endDateOnlyAddsLessThanOrEqualPredicateAndNullAddsNone() {
        LocalDateTime endDate = LocalDateTime.of(2024, 5, 20, 10, 30);

        Recorder withEnd = new Recorder();
        Predicate result = runSpec(MedicationDosageSpecification.hasDateRange(null, endDate), withEnd);
        assertNotNull(result);
        assertEquals(1, withEnd.calls.stream().filter("lessThanOrEqualTo"::equals).count());
        assertEquals(0, withEnd.calls.stream().filter("greaterThanOrEqualTo"::equals).count());
        int idx = withEnd.calls.indexOf("lessThanOrEqualTo");
        assertSame(endDate, withEnd.args.get(idx)[1]);
        assertEquals(1, withEnd.andArraySize);

        Recorder withoutEnd = new Recorder();
        runSpec(MedicationDosageSpecification.hasDateRange(null, null), withoutEnd);
        assertTrue(withoutEnd.calls.stream().noneMatch("lessThanOrEqualTo"::equals));
        assertEquals(0, withoutEnd.andArraySize);
    }
}
