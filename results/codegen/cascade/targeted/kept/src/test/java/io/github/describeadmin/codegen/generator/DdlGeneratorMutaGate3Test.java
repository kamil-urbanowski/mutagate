package io.github.describeadmin.codegen.generator;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.describeadmin.codegen.model.FieldSpec;
import io.github.describeadmin.codegen.model.FieldType;
import io.github.describeadmin.codegen.model.Layout;
import io.github.describeadmin.codegen.model.ModuleSpec;
import org.junit.jupiter.api.Test;

import java.util.List;

class DdlGeneratorMutaGate3Test {

    @Test
    void nullableColumnGeneratedAsNull() {
        // a single nullable field
        FieldSpec nullableField = new FieldSpec(
                "foo",
                "foo",
                FieldType.STRING,
                null,
                null,
                null,
                true,
                "foo comment",
                FieldSpec.QueryMode.EQ,
                false);

        ModuleSpec spec = new ModuleSpec(
                "com.example",
                "demo",
                "FooEntity",
                "foo_table",
                "foo table",
                "/foo",
                /*layout*/ null,
                /*layoutOrigin*/ null,
                List.of(nullableField));

        String ddl = DdlGenerator.generate(spec);

        // the column should contain NULL (not NOT NULL)
        assertThat(ddl)
                .containsPattern("\\bfoo\\b\\s+\\S+\\s+NULL\\b")
                .doesNotContainPattern("\\bfoo\\b\\s+\\S+\\s+NOT NULL\\b");
    }
}
