package com.ciaranmckenna.medical_event_tracker.repository;

import com.ciaranmckenna.medical_event_tracker.dto.MedicationDosageSearchRequest;
import com.ciaranmckenna.medical_event_tracker.entity.DosageSchedule;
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
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicationDosageSpecificationMutaGate1Test {

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, String description, InvocationHandler custom) {
        return (T) Proxy.newProxyInstance(
                type.getClassLoader(),
                new Class<?>[]{type},
                (p, method, args) -> {
                    switch (method.getName()) {
                        case "toString":
                            if (method.getParameterCount() == 0) {
                                return description;
                            }
                            break;
                        case "hashCode":
                            if (method.getParameterCount() == 0) {
                                return System.identityHashCode(p);
                            }
                            break;
                        case "equals":
                            if (method.getParameterCount() == 1) {
                                return p == args[0];
                            }
                            break;
                        default:
                            break;
                    }
                    return custom == null ? null : custom.invoke(p, method, args);
                });
    }

    private static Predicate predicate(String description) {
        return proxy(Predicate.class, description, null);
    }

    private static Path<?> path(String field) {
        return proxy(Path.class, "path(" + field + ")", (p, method, args) -> {
            if (method.getName().equals("in") && args != null && args.length == 1
                    && args[0] instanceof java.util.Collection<?> c) {
                return predicate("in(" + field + "," + c + ")");
            }
            return null;
        });
    }

    private static Root<MedicationDosage> root() {
        @SuppressWarnings("unchecked")
        Root<MedicationDosage> r = proxy(Root.class, "root", (p, method, args) -> {
            if (method.getName().equals("get") && args != null && args.length == 1
                    && args[0] instanceof String s) {
                return path(s);
            }
            return null;
        });
        return r;
    }

    private static CriteriaBuilder builder() {
        return proxy(CriteriaBuilder.class, "cb", (p, method, args) -> {
            switch (method.getName()) {
                case "equal":
                    return predicate("eq(" + args[0] + "," + args[1] + ")");
                case "greaterThanOrEqualTo":
                    return predicate("ge(" + args[0] + "," + args[1] + ")");
                case "lessThanOrEqualTo":
                    return predicate("le(" + args[0] + "," + args[1] + ")");
                case "and":
                    if (args.length == 1 && args[0] instanceof Predicate[] preds) {
                        return predicate("and" + Arrays.toString(preds));
                    }
                    return null;
                default:
                    return null;
            }
        });
    }

    @Test
    void createSpecificationBuildsPredicatesOnlyForProvidedFilters() {
        UUID patientId = UUID.randomUUID();
        UUID medicationId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 8, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 31, 20, 0);

        MedicationDosageSearchRequest full = new MedicationDosageSearchRequest(
                patientId,
                List.of(medicationId),
                List.of(DosageSchedule.AM, DosageSchedule.PM),
                Boolean.FALSE,
                start,
                end,
                0,
                10,
                null,
                null);

        Predicate fullResult = MedicationDosageSpecification.createSpecification(full)
                .toPredicate(root(), null, builder());

        assertEquals(
                "and[eq(path(patientId)," + patientId + "), "
                        + "in(medicationId,[" + medicationId + "]), "
                        + "in(schedule,[AM, PM]), "
                        + "eq(path(administered),false), "
                        + "ge(path(administrationTime)," + start + "), "
                        + "le(path(administrationTime)," + end + ")]",
                fullResult.toString());

        MedicationDosageSearchRequest minimal = new MedicationDosageSearchRequest(
                patientId,
                List.of(),
                List.of(),
                null,
                null,
                null,
                0,
                10,
                null,
                null);

        Predicate minimalResult = MedicationDosageSpecification.createSpecification(minimal)
                .toPredicate(root(), null, builder());

        assertEquals("and[eq(path(patientId)," + patientId + ")]", minimalResult.toString());

        MedicationDosageSearchRequest endOnly = new MedicationDosageSearchRequest(
                patientId,
                null,
                null,
                Boolean.TRUE,
                null,
                end,
                0,
                10,
                null,
                null);

        Predicate endOnlyResult = MedicationDosageSpecification.createSpecification(endOnly)
                .toPredicate(root(), null, builder());

        assertEquals(
                "and[eq(path(patientId)," + patientId + "), "
                        + "eq(path(administered),true), "
                        + "le(path(administrationTime)," + end + ")]",
                endOnlyResult.toString());
    }
}
