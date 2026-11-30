package io.github.describeadmin.codegen.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FieldSpecMutaGate1Test {

    @Test
    void sqlColumnTypeWithLengthShouldRespectSpecifiedLength() {
        // String type requires length, default is 255
        FieldSpec field1 = new FieldSpec(
                "name1",         // name
                "name1_col",     // column
                FieldType.STRING, // type
                128,             // length
                null,            // precision
                null,            // scale
                false,           // nullable
                "comment",       // comment
                FieldSpec.QueryMode.EQ, // query
                false            // indexed
        );
        assertEquals("VARCHAR(128)", field1.sqlColumnType(),
                "Type STRING should include specified length");

        // When length is null, default 255 should be used
        FieldSpec field2 = new FieldSpec(
                "name2",
                "name2_col",
                FieldType.STRING,
                null,
                null,
                null,
                false,
                "comment",
                FieldSpec.QueryMode.EQ,
                false
        );
        assertEquals("VARCHAR(255)", field2.sqlColumnType(),
                "Type STRING should default to length 255 when length is null");
    }
}
