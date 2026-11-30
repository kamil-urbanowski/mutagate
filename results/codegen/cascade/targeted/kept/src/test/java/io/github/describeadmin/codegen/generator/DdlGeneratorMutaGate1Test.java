package io.github.describeadmin.codegen.generator;

import io.github.describeadmin.codegen.model.FieldSpec;
import io.github.describeadmin.codegen.model.ModuleSpec;
import io.github.describeadmin.codegen.model.FieldType;
import io.github.describeadmin.codegen.model.Layout;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DdlGeneratorMutaGate1Test {

    @Test
    void testEscapeInGeneratedDDL() {
        // Dummy field specification – the values are irrelevant for the test.
        FieldSpec dummy = new FieldSpec(
                "name",
                "name",
                FieldType.STRING,
                null,
                null,
                null,
                true,
                "",
                FieldSpec.QueryMode.NONE,
                false
        );

        // 1. Comment without quotes should appear unchanged.
        ModuleSpec simpleSpec = new ModuleSpec(
                "com.example",
                "demo",
                "Demo",
                "demo_table",
                "Simple comment",
                "",
                null,
                null,
                List.of(dummy)
        );
        String ddlSimple = DdlGenerator.generate(simpleSpec);
        assertThat(ddlSimple).contains("Simple comment");

        // 2. Comment containing single quotes must be escaped (two consecutive quotes).
        ModuleSpec quoteSpec = new ModuleSpec(
                "com.example",
                "demo",
                "Demo",
                "demo_table",
                "O'Reilly's test",
                "",
                null,
                null,
                List.of(dummy)
        );
        String ddlQuote = DdlGenerator.generate(quoteSpec);
        assertThat(ddlQuote).contains("O''Reilly''s test");
    }
}
