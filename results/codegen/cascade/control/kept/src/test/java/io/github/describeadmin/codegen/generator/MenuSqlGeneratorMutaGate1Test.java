package io.github.describeadmin.codegen.generator;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.describeadmin.codegen.model.ModuleSpec;
import java.util.Collections;
import org.junit.jupiter.api.Test;

class MenuSqlGeneratorMutaGate1Test {

    @Test
    void testGenerateRouteAndPerms() {
        // Arrange: a simple ModuleSpec that does not start with "/api"
        ModuleSpec spec = new ModuleSpec(
                "com.example",
                "testmod",
                "TestEntity",
                "test_entity",
                "Some test module",
                "/foo",               // apiPrefix without /api prefix
                null,                 // layout
                null,                 // layoutOrigin
                Collections.emptyList()
        );

        // Act
        String sql = MenuSqlGenerator.generate(spec);

        // Basic sanity checks on insert counts
        int menuInsertCount = sql.split("INSERT INTO sys_menu").length - 1;
        int roleInsertCount = sql.split("INSERT INTO sys_role_menu").length - 1;
        assertThat(menuInsertCount).as("Expected 5 sys_menu inserts (root, menu, 3 buttons)")
                .isEqualTo(5);
        assertThat(roleInsertCount).as("Expected 1 sys_role_menu insert")
                .isEqualTo(1);

        // Existential checks for each permission code
        assertThat(sql).contains("'testmod:add'").contains("'testmod:edit'")
                .contains("'testmod:remove'").contains("'testmod:list'");

        // Verify that the permissions appear in the expected order (add, edit, remove)
        int idxAdd = sql.indexOf("'testmod:add'");
        int idxEdit = sql.indexOf("'testmod:edit'");
        int idxRemove = sql.indexOf("'testmod:remove'");
        assertThat(idxAdd).as("'add' appears before 'edit'").isLessThan(idxEdit);
        assertThat(idxEdit).as("'edit' appears before 'remove'").isLessThan(idxRemove);

        // Verify that the route was not prefixed by /api
        assertThat(sql).contains("'/foo'").doesNotContain("'/api/foo'");
        // Verify that the root path used in the generated root directory remains unchanged
        assertThat(sql).contains("'/biz'");
        // Verify that the root directory uses the expected layout
        assertThat(sql).contains("'BasicLayout'");
    }
}
