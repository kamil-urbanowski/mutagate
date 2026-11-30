package io.github.describeadmin.codegen.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FieldSpecMutaGate3Test {

    @Test
    void testSqlColumnTypeWithPrecisionAndNullScale() {
        // DECIMAL types require precision, and if scale is null the code should
        // default to 2. A negated conditional mutation would produce "null".
        FieldSpec field = new FieldSpec(
                "budget",          // name
                "budget",          // column
                FieldType.DECIMAL, // type
                null,              // length (irrelevant for DECIMAL)
                18,                // precision
                null,              // scale
                false,             // nullable
                "预算",             // comment
                FieldSpec.QueryMode.NONE,
                false              // indexed
        );

        // Expected: DECIMAL(18,2)
        assertEquals("DECIMAL(18,2)", field.sqlColumnType());
    }
}
