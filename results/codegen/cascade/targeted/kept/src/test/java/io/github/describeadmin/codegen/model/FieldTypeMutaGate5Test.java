package io.github.describeadmin.codegen.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * Tests the {@link FieldType#needsPrecision()} method against mutation that
 * forces it to always return {@code true}.  The original implementation
 * should give the correct value for each enum constant.
 */
class FieldTypeMutaGate5Test {

    @Test
    void testNeedsPrecisionMatchesEnumDefinition() {
        // DECIMAL explicitly needs precision
        assertThat(FieldType.DECIMAL.needsPrecision()).isTrue();
        // All other types should not need precision
        assertThat(FieldType.STRING.needsPrecision()).isFalse();
        assertThat(FieldType.TEXT.needsPrecision()).isFalse();
        assertThat(FieldType.INT.needsPrecision()).isFalse();
        assertThat(FieldType.LONG.needsPrecision()).isFalse();
        assertThat(FieldType.FLAG.needsPrecision()).isFalse();
        assertThat(FieldType.DATE.needsPrecision()).isFalse();
        assertThat(FieldType.DATETIME.needsPrecision()).isFalse();
    }
}
