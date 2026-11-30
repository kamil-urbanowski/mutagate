package io.github.describeadmin.codegen.generator;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.describeadmin.codegen.model.FieldSpec;
import io.github.describeadmin.codegen.model.FieldType;
import io.github.describeadmin.codegen.model.Layout;
import io.github.describeadmin.codegen.model.ModuleSpec;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("DDL Generator Mutagenic Tests")
class DdlGeneratorMutaGate1Test {

    @Test
    @DisplayName("DDL properly escapes single quotes and respects nullable flag")
    void ddlEscapesCommentsAndNullable() {
        // Prepare fields: one nullable with a single quote, one non‑nullable
        List<FieldSpec> fields = new ArrayList<>();
        fields.add(
                new FieldSpec(
                        "name",
                        "name",
                        FieldType.STRING,
                        null,
                        null,
                        null,
                        true,
                        "John's account",
                        FieldSpec.QueryMode.NONE,
                        false));
        fields.add(
                new FieldSpec(
                        "title",
                        "title",
                        FieldType.STRING,
                        null,
                        null,
                        null,
                        false,
                        "Title",
                        FieldSpec.QueryMode.NONE,
                        false));

        // Build a minimal ModuleSpec (only fields used by DdlGenerator)
        ModuleSpec spec =
                new ModuleSpec(
                        "pkg",
                        "module",
                        "entity",
                        "test_table",
                        "Test comment",
                        "apiPrefix",
                        null,
                        null,
                        fields);

        String ddl = DdlGenerator.generate(spec);

        // The nullable field should use NOT NULL or NULL accordingly
        assertThat(ddl).contains("name");
        assertThat(ddl)
                .contains("NULL COMMENT 'John''s account'")
                .doesNotContain("John's account");

        // The non‑nullable field should use NOT NULL
        assertThat(ddl).contains("title");
        assertThat(ddl).contains("NOT NULL COMMENT 'Title'");

        // Verify audit columns are still present (covered by existing tests)
        assertThat(ddl)
                .contains("create_by")
                .contains("deleted")
                .contains("PRIMARY KEY (id)");
    }
}
