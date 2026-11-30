package io.github.describeadmin.codegen.model;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.describeadmin.codegen.model.FieldSpec.QueryMode;
import io.github.describeadmin.codegen.model.Layout;
import java.util.List;
import org.junit.jupiter.api.Test;

class ModuleSpecMutaGate1Test {

    @Test
    void queryFieldsKeepsOnlyFieldsWithNonNoneQueryMode() {
        FieldSpec queryField = new FieldSpec(
                "name",
                "name",
                FieldType.STRING,
                128,
                null,
                null,
                false,
                null,
                QueryMode.EQ,
                false);

        FieldSpec noneField = new FieldSpec(
                "title",
                "title",
                FieldType.STRING,
                128,
                null,
                null,
                true,
                null,
                QueryMode.NONE,
                false);

        ModuleSpec spec = new ModuleSpec(
                "com.example.demo",
                "project",
                "Project",
                "biz_project",
                "项目",
                "/api/project",
                Layout.NESTED,
                "default",
                List.of(queryField, noneField));

        List<FieldSpec> filtered = spec.queryFields();

        assertThat(filtered).hasSize(1);
        assertThat(filtered).containsExactly(queryField);
        assertThat(filtered).doesNotContain(noneField);
    }
}
