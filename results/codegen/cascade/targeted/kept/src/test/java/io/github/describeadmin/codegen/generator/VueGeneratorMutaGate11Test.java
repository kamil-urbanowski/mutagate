package io.github.describeadmin.codegen.generator;

import io.github.describeadmin.codegen.model.FieldSpec;
import io.github.describeadmin.codegen.model.FieldType;
import io.github.describeadmin.codegen.model.ModuleSpec;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class VueGeneratorMutaGate11Test {

    @Test
    void thatNonNullableFieldAddsRequiredRule() {
        // Arrange: create a spec with a single non‑nullable field
        FieldSpec nameField = new FieldSpec(
                "name",           // name
                "name",           // column
                FieldType.STRING, // type
                null,             // length
                null,             // precision
                null,             // scale
                false,            // nullable
                "name",           // comment
                FieldSpec.QueryMode.NONE, // query
                false             // indexed
        );

        ModuleSpec spec = new ModuleSpec(
                "com.example",
                "user",
                "User",
                "users",
                "user entity",
                "/api/user",
                null,             // layout
                null,             // layoutOrigin
                List.of(nameField)
        );

        // Act: generate page source
        String page = VueGenerator.page(spec);

        // The required rule must appear for the non‑nullable field
        String expectedRule = "  name: [{ required: true, message: '请填写name', trigger: 'blur' }],";
        assertThat(page).contains(expectedRule);

        // The comment that appears when *all* fields are nullable must not be present
        String nullableComment = "  // spec 中所有字段均可空，无必填校验";
        assertThat(page).doesNotContain(nullableComment);
    }
}
