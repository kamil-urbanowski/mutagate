package io.github.describeadmin.codegen.generator;

import io.github.describeadmin.codegen.model.FieldSpec;
import io.github.describeadmin.codegen.model.FieldType;
import io.github.describeadmin.codegen.model.ModuleSpec;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("VueGenerator.page() - 命名与检索字段缺失时的行为")
class VueGeneratorMutaGate1Test {

    @Test
    @DisplayName("无检索字段时页面生成不包含搜索相关代码并给出合适注释")
    void pageWithoutQueryFields() {
        // Arrange: 一个字段 - 简单字符串，无查询字段
        FieldSpec field = new FieldSpec(
                "name",            // name
                "name",            // column
                FieldType.STRING,  // type
                null,              // length
                null,              // precision
                null,              // scale
                true,              // nullable
                "名称",            // comment
                FieldSpec.QueryMode.NONE, // query
                false              // indexed
        );

        ModuleSpec spec = new ModuleSpec(
                "com.example",     // basePackage
                "test",            // module
                "Test",            // entity
                "test_table",      // table
                "测试模块",        // comment
                "/api/test",       // apiPrefix
                null,              // layout
                null,              // layoutOrigin
                List.of(field)     // fields
        );

        // Act
        String pageSource = VueGenerator.page(spec);

        // Assert

        // 1. 检索字段缺失时，应输出注释说明
        assertThat(pageSource)
                .as("检索字段缺失时应注释说明")
                .contains("  // spec 中没有 query 字段，无查询条件");

        // 2. 生成的页面不应该包含 useSearchForm 的 import
        assertThat(pageSource)
                .as("页面中不应出现 useSearchForm 的 import")
                .doesNotContain("import { useSearchForm");

        // 3. 生成的页面不包含 SearchFormBar 组件
        assertThat(pageSource)
                .as("页面中不应出现 SearchFormBar 组件")
                .doesNotContain("<SearchFormBar />");

        // 4. 检索相关的 JavaScript 代码块应为空（无 searchScript）
        assertThat(pageSource)
                .as("页面中不应包含检索脚本")
                .doesNotContain("useSearchForm");

        // 5. 仍然应包含表格列，且不受检索字段影响
        assertThat(pageSource)
                .as("表格列应正常生成")
                .contains("<ElTableColumn prop=\"name\"");

        // 6. 仍然应正确生成表单字段
        assertThat(pageSource)
                .as("表单字段应正常生成")
                .contains("ElFormItem");

        // 7. 确认分页按钮仍存在
        assertThat(pageSource)
                .as("分页按钮应存在")
                .contains("ElPagination");
    }
}
