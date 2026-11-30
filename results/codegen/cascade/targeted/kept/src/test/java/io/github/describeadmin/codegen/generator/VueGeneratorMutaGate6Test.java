package io.github.describeadmin.codegen.generator;

import io.github.describeadmin.codegen.model.FieldSpec;
import io.github.describeadmin.codegen.model.FieldType;
import io.github.describeadmin.codegen.model.ModuleSpec;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VueGeneratorMutaGate6Test {

    @Test
    void nullableFieldDoesNotGenerateRule() {
        // nullable = true
        FieldSpec nullable =
                new FieldSpec(
                        "nullable",
                        "nullable",
                        FieldType.STRING,
                        null,
                        null,
                        null,
                        true,
                        "nullable",
                        FieldSpec.QueryMode.NONE,
                        false);

        // nullable = false (required)
        FieldSpec required =
                new FieldSpec(
                        "required",
                        "required",
                        FieldType.STRING,
                        null,
                        null,
                        null,
                        false,
                        "required",
                        FieldSpec.QueryMode.NONE,
                        false);

        ModuleSpec spec =
                new ModuleSpec(
                        "com.example",
                        "sample",
                        "Sample",
                        "sample",
                        "sample comment",
                        "/api/sample",
                        null, // Layout is not needed for the test
                        "origin",
                        List.of(required, nullable));

        String page = VueGenerator.page(spec);

        // Extract the body of the rules object
        int startIdx = page.indexOf("const rules = {");
        assertTrue(startIdx >= 0, "rules object not found");
        int endIdx = page.indexOf("};", startIdx);
        assertTrue(endIdx >= 0, "rules closing brace not found");

        String rulesBody = page.substring(startIdx + "const rules = {".length(), endIdx).trim();

        // Count non‑nullable required rules
        long ruleCount = java.util.Arrays.stream(rulesBody.split("\n"))
                .map(String::trim)
                .filter(line -> line.contains("required:"))
                .count();

        // Only the non‑nullable field should produce a rule
        assertEquals(
                1,
                ruleCount,
                "Expected rule count to match non‑nullable fields");
    }
}
