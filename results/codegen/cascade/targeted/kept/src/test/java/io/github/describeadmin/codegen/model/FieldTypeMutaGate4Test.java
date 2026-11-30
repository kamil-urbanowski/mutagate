package io.github.describeadmin.codegen.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("FieldType mutation guard")
class FieldTypeMutaGate4Test {

    @Test
    @DisplayName("字段类型是否需要长度修饰符")
    void needsLengthFlagAccuracy() {
        // 普通字符串字段需要长度
        assertThat(FieldType.STRING.needsLength())
                .as("STRING should require a length")
                .isTrue();

        // TEXT 字段不需要长度
        assertThat(FieldType.TEXT.needsLength())
                .as("TEXT should not require a length")
                .isFalse();

        // DECIMAL 字段不需要长度，但需要精度
        assertThat(FieldType.DECIMAL.needsLength())
                .as("DECIMAL should not require a length")
                .isFalse();

        // FLAG、INT 等字段不需要长度
        for (FieldType t : new FieldType[] {
                FieldType.FLAG, FieldType.INT, FieldType.LONG, FieldType.DATE, FieldType.DATETIME
        }) {
            assertThat(t.needsLength())
                    .as(t + " should not require a length")
                    .isFalse();
        }

        // 复合字段的精度检查
        assertThat(FieldType.DECIMAL.needsPrecision())
                .as("DECIMAL should require precision")
                .isTrue();
    }
}
