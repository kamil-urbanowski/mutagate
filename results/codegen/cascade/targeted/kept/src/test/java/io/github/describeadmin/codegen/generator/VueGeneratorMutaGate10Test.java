package io.github.describeadmin.codegen.generator;

import io.github.describeadmin.codegen.model.FieldSpec;
import io.github.describeadmin.codegen.model.FieldType;
import io.github.describeadmin.codegen.model.ModuleSpec;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class VueGeneratorMutaGate10Test {

    @Test
    @DisplayName("no query fields -> comment about no query should exist")
    void commentPresentWhenNoQuery() {
        // Field with no query mode
        FieldSpec field = new FieldSpec(
                "id",
                "id",
                FieldType.INT,
                null,
                null,
                null,
                true,
                "ID",
                FieldSpec.QueryMode.NONE,
                false);

        // Construct a ModuleSpec without any query fields
        ModuleSpec spec = new ModuleSpec(
                "com.example",
                "test",
                "Test",
                "test",
                "Test entity",
                "/api/test",
                null,                // layout can be null for the test
                "",                  // layoutOrigin can be empty
                List.of(field));     // only one field, no query fields

        String page = VueGenerator.page(spec);

        // The comment should be present when there are no query fields
        assertTrue(page.contains("  // spec 中没有 query 字段，无查询条件"),
                "Expected comment about no query fields to be present");
    }
}
