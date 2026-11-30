package io.github.describeadmin.codegen.model;

import io.github.describeadmin.codegen.model.FieldSpec.QueryMode;
import io.github.describeadmin.codegen.model.FieldType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FieldSpecMutaGate4Test {

    @Test
    void sqlColumnTypeIncorporatesLength() {
        // FieldType.STRING requires a length; specify 128
        FieldSpec fieldWithLength = new FieldSpec(
                "projectName", // name
                "project_name", // column
                FieldType.STRING, // type
                128, // length
                null, // precision
                null, // scale
                false, // nullable
                "项目名称", // comment
                QueryMode.NONE, // query
                false // indexed
        );

        assertEquals(
                "VARCHAR(128)",
                fieldWithLength.sqlColumnType(),
                "sqlColumnType() should include the explicitly provided length");

        // When length is null, it defaults to 255
        FieldSpec fieldNullLength = new FieldSpec(
                "description",
                "description",
                FieldType.STRING,
                null, // default length
                null,
                null,
                true,
                "描述",
                QueryMode.NONE,
                false
        );

        assertEquals(
                "VARCHAR(255)",
                fieldNullLength.sqlColumnType(),
                "sqlColumnType() should default to length 255 when not specified");
    }
}
