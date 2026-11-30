package io.github.describeadmin.codegen.model;

import io.github.describeadmin.codegen.model.FieldType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FieldTypeMutaGate3Test {

    @Test
    void keyReturnsCorrectString() {
        assertThat(FieldType.STRING.key()).isEqualTo("string");
        assertThat(FieldType.TEXT.key()).isEqualTo("text");
        assertThat(FieldType.INT.key()).isEqualTo("int");
        assertThat(FieldType.LONG.key()).isEqualTo("long");
        assertThat(FieldType.DECIMAL.key()).isEqualTo("decimal");
        assertThat(FieldType.FLAG.key()).isEqualTo("flag");
        assertThat(FieldType.DATE.key()).isEqualTo("date");
        assertThat(FieldType.DATETIME.key()).isEqualTo("datetime");
    }
}
