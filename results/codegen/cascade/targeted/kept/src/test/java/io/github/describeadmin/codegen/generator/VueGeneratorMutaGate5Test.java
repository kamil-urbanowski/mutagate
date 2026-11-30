package io.github.describeadmin.codegen.generator;

import io.github.describeadmin.codegen.model.FieldSpec;
import io.github.describeadmin.codegen.model.FieldType;
import io.github.describeadmin.codegen.model.ModuleSpec;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class VueGeneratorMutaGate5Test {

    @Test
    void requiredFieldsProduceValidationRules() {
        // Arrange: create a simple spec with one required and one nullable field
        FieldSpec requiredField = new FieldSpec(
                "name",
                "name",
                FieldType.STRING,
                null, null, null,
                false,                     // not nullable -> should get rule
                "名称",
                FieldSpec.QueryMode.NONE,
                false
        );
        FieldSpec nullableField = new FieldSpec(
                "desc",
                "desc",
                FieldType.TEXT,
                null, null, null,
                true,                      // nullable -> no rule
                "描述",
                FieldSpec.QueryMode.NONE,
                false
        );

        ModuleSpec spec = new ModuleSpec(
                "",                     // basePackage
                "test",                 // module
                "Test",                 // entity
                "test",                 // table
                "测试模块",             // comment
                "/api/test",            // apiPrefix
                null,                   // layout (can be null)
                "",                     // layoutOrigin
                List.of(requiredField, nullableField)   // fields
        );

        // Act: generate page content
        String page = VueGenerator.page(spec);

        // Assert: the required field has a validation rule, the nullable field does not
        String ruleRequired = "  name: [{ required: true, message: '请填写名称', trigger: 'blur' }],";
        String ruleNullable = "  desc: [{ required: true, message: '请填写描述', trigger: 'blur' }],";

        assertTrue(page.contains(ruleRequired),
                "Expected validation rule for required field 'name' is missing");
        assertTrue(!page.contains(ruleNullable),
                "Unexpected validation rule for nullable field 'desc' should not exist");
    }
}
