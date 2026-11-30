package io.github.describeadmin.codegen.model;

import io.github.describeadmin.codegen.model.FieldSpec.QueryMode;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FieldSpecMutaGate1Test {

    @Test
    void sqlColumnTypeReturnsCorrectSqlForDifferentTypesAndDefaults() {
        // STRING with default length (null)
        var stringDefaultLen = new FieldSpec(
                "foo",
                "foo",
                FieldType.STRING,
                null,
                null,
                null,
                false,
                "",
                QueryMode.NONE,
                false
        );
        assertThat(stringDefaultLen.sqlColumnType()).isEqualTo("VARCHAR(255)");

        // STRING with explicit length
        var stringExplicitLen = new FieldSpec(
                "bar",
                "bar",
                FieldType.STRING,
                128,
                null,
                null,
                false,
                "",
                QueryMode.NONE,
                false
        );
        assertThat(stringExplicitLen.sqlColumnType()).isEqualTo("VARCHAR(128)");

        // DECIMAL with default precision and scale (null)
        var decimalDefault = new FieldSpec(
                "amt",
                "amt",
                FieldType.DECIMAL,
                null,
                null,
                null,
                false,
                "",
                QueryMode.NONE,
                false
        );
        assertThat(decimalDefault.sqlColumnType()).isEqualTo("DECIMAL(18,2)");

        // DECIMAL with explicit precision, default scale
        var decimalPrecisionOnly = new FieldSpec(
                "amt2",
                "amt2",
                FieldType.DECIMAL,
                null,
                10,
                null,
                false,
                "",
                QueryMode.NONE,
                false
        );
        assertThat(decimalPrecisionOnly.sqlColumnType()).isEqualTo("DECIMAL(10,2)");

        // DECIMAL with explicit scale, default precision
        var decimalScaleOnly = new FieldSpec(
                "amt3",
                "amt3",
                FieldType.DECIMAL,
                null,
                null,
                5,
                false,
                "",
                QueryMode.NONE,
                false
        );
        assertThat(decimalScaleOnly.sqlColumnType()).isEqualTo("DECIMAL(18,5)");

        // INT type (neither length nor precision needed)
        var intField = new FieldSpec(
                "cnt",
                "cnt",
                FieldType.INT,
                null,
                null,
                null,
                false,
                "",
                QueryMode.NONE,
                false
        );
        assertThat(intField.sqlColumnType()).isEqualTo("INT");
    }
}
