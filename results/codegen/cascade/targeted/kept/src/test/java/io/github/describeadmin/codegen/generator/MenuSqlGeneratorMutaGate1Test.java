package io.github.describeadmin.codegen.generator;

import io.github.describeadmin.codegen.model.Layout;
import io.github.describeadmin.codegen.model.ModuleSpec;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class MenuSqlGeneratorMutaGate1Test {

    @Test
    void grantToAdminFragmentMustAppearInGeneratedSql() {
        ModuleSpec spec = new ModuleSpec(
                "com.example",
                "project",
                "Project",
                "project",
                "项目管理",
                "/api/project",
                null,   // Layout can be null for this test
                null,   // layoutOrigin can be null
                List.of() // empty fields list
        );

        String sql = MenuSqlGenerator.generate(spec);

        // The grantToAdmin method should add a row to sys_role_menu.
        // If the method returns an empty string, this line will be missing.
        assertThat(sql).contains("INSERT INTO sys_role_menu")
                       .contains("project:%")   // LIKE '%module:%' part
                       .contains("/biz");       // ROOT_PATH part
    }
}
