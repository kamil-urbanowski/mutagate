package io.github.describeadmin.codegen.generator;

import io.github.describeadmin.codegen.model.FieldSpec;
import io.github.describeadmin.codegen.model.FieldType;
import io.github.describeadmin.codegen.model.ModuleSpec;
import io.github.describeadmin.codegen.generator.DdlGenerator;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

final class DdlGeneratorMutaGate4Test {

    @Test
    void ddlContainsFieldSqlColumnType() {
        // Arrange – create a simple ModuleSpec with one field
        FieldSpec field = new FieldSpec(
                "demo",              // name
                "demo_col",          // column
                FieldType.values()[0], // any FieldType value
                null,                // length
                null,                // precision
                null,                // scale
                false,               // nullable
                "Demo field",        // comment
                FieldSpec.QueryMode.NONE,
                false                // indexed
        );

        ModuleSpec module = new ModuleSpec(
                "com.example",          // basePackage
                "demo",                 // module
                "DemoEntity",           // entity
                "demo_table",           // table
                "Demo comment",         // comment
                "/api/demo",            // apiPrefix
                null,                   // layout
                "",                     // layoutOrigin
                List.of(field)          // fields
        );

        // Act – generate the DDL
        String ddl = DdlGenerator.generate(module);

        // Assert – the DDL should contain the SQL column type of the field
        String expectedType = field.sqlColumnType();
        assertThat(ddl).contains(expectedType);
    }
}
