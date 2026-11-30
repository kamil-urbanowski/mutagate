package io.github.describeadmin.codegen.model;

import io.github.describeadmin.codegen.model.FieldSpec;
import io.github.describeadmin.codegen.model.FieldType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FieldSpecMutaGate5Test {

    @Test
    void sqlColumnTypeReturnsCorrectSqlForIntegerType() {
        FieldSpec field = new FieldSpec(
                "id",          // name
                "id",          // column
                FieldType.INT, // type
                null,          // length (not needed)
                null,          // precision (not needed)
                null,          // scale
                false,         // nullable
                null,          // comment
                FieldSpec.QueryMode.NONE, // query
                false          // indexed
        );

        // For a type that neither needs length nor precision, sqlColumnType
        // must return its SQL type name, e.g. "INT".  If the method were
        // mutated to return an empty string, this assertion would fail.
        assertThat(field.sqlColumnType()).isEqualTo("INT");
    }
}
