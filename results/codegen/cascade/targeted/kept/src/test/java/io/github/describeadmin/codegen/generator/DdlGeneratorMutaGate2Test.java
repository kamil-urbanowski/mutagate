package io.github.describeadmin.codegen.generator;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.describeadmin.codegen.model.FieldSpec;
import io.github.describeadmin.codegen.model.ModuleSpec;
import io.github.describeadmin.codegen.model.FieldType;
import java.util.List;
import org.junit.jupiter.api.Test;

public class DdlGeneratorMutaGate2Test {

    @Test
    void escapedCommentPreserved() {
        FieldSpec userField = new FieldSpec(
                "userName",
                "user_name",
                FieldType.STRING,
                null,   // length
                null,   // precision
                null,   // scale
                false,  // nullable
                "User's name",
                FieldSpec.QueryMode.NONE,
                false   // indexed
        );

        ModuleSpec spec = new ModuleSpec(
                "com.example.demo",
                "project",
                "ProjectEntity",
                "biz_project",
                "Project table",
                "/api/project",
                null,   // layout
                null,   // layoutOrigin
                List.of(userField)
        );

        String ddl = DdlGenerator.generate(spec);

        // The field comment should contain the escaped single-quote
        assertThat(ddl).contains("COMMENT 'User''s name'");
    }
}
