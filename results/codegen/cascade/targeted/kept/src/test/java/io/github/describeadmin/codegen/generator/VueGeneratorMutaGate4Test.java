package io.github.describeadmin.codegen.generator;

import io.github.describeadmin.codegen.model.FieldSpec;
import io.github.describeadmin.codegen.model.FieldType;
import io.github.describeadmin.codegen.model.FieldSpec.QueryMode;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class VueGeneratorMutaGate4Test {

    @Test
    void formModelProducesCorrectFieldInitializers() throws Exception {
        // Arrange: one sample field
        FieldSpec field = new FieldSpec(
            "name",                    // name
            "name",                    // column
            FieldType.STRING,          // type
            255,                       // length
            null,                      // precision
            null,                      // scale
            false,                     // nullable
            "Name",                    // comment
            QueryMode.NONE,            // query
            false                      // indexed
        );

        List<FieldSpec> fields = List.of(field);

        // Act: invoke the private formModel method via reflection
        Method formModelMethod = VueGenerator.class.getDeclaredMethod("formModel", List.class, String.class);
        formModelMethod.setAccessible(true);
        String result = (String) formModelMethod.invoke(null, fields, "  ");

        // Assert: the generated line must contain the field and its initial value
        assertThat(result)
            .as("formModel must include the field name with its initial value")
            .isEqualTo("  name: '',");
    }
}
