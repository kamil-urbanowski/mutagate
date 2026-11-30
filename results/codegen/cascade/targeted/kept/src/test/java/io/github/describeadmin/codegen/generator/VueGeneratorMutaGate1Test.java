package io.github.describeadmin.codegen.generator;

import io.github.describeadmin.codegen.model.FieldSpec;
import io.github.describeadmin.codegen.model.FieldType;
import io.github.describeadmin.codegen.model.ModuleSpec;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

final class VueGeneratorMutaGate1Test {

    @Test
    void decimalScaleIsReflectedInPrecision() {
        // A DECIMAL field with a non‑null scale (3). The generated Vue component
        // must use that value for the :precision attribute.
        FieldSpec decimalField = new FieldSpec(
                "price",
                "price",
                FieldType.DECIMAL,
                null,          // length
                null,          // precision
                3,             // scale
                false,         // nullable
                "price",
                FieldSpec.QueryMode.NONE,
                false          // indexed
        );

        ModuleSpec spec = new ModuleSpec(
                "com.example",          // basePackage
                "testmodule",          // module
                "Test",                // entity
                "test",                // table
                "Test module",         // comment
                "/api/testmodule",     // apiPrefix
                null,                  // layout
                null,                  // layoutOrigin
                List.of(decimalField)   // fields
        );

        String page = VueGenerator.page(spec);
        assertThat(page).contains(":precision=\"3\"");
    }
}
