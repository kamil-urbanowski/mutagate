package io.github.describeadmin.codegen;

import io.github.describeadmin.codegen.model.FieldSpec;
import io.github.describeadmin.codegen.model.Layout;
import io.github.describeadmin.codegen.model.ModuleSpec;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

final class CodegenCliMutaGate10Test {

    @Test
    void planMustReturnAllExpectedFiles() {
        List<FieldSpec> fields = new ArrayList<>();
        ModuleSpec spec = new ModuleSpec(
                "com.example",
                "demo",
                "TestEntity",
                "test_table",
                "Test comment",
                "/api/test",
                Layout.NESTED,
                "spec",
                fields
        );

        Path outDir = Path.of("out");
        Path frontendOut = outDir.resolve("frontend");

        Map<Path, String> plan = CodegenCli.plan(spec, outDir, frontendOut);

        assertEquals(8, plan.size(), "Plan should contain 8 entries");

        assertTrue(plan.containsKey(
                outDir.resolve("src/main/java")
                        .resolve(pkgPath(spec.packageOf("entity")))
                        .resolve(spec.entityClass() + ".java")
        ), "Entity Java file missing in plan");

        assertTrue(plan.containsKey(
                outDir.resolve("src/main/java")
                        .resolve(pkgPath(spec.packageOf("mapper")))
                        .resolve(spec.mapperClass() + ".java")
        ), "Mapper Java file missing in plan");

        assertTrue(plan.containsKey(
                outDir.resolve("src/main/java")
                        .resolve(pkgPath(spec.packageOf("service")))
                        .resolve(spec.serviceClass() + ".java")
        ), "Service Java file missing in plan");

        assertTrue(plan.containsKey(
                outDir.resolve("src/main/java")
                        .resolve(pkgPath(spec.packageOf("controller")))
                        .resolve(spec.controllerClass() + ".java")
        ), "Controller Java file missing in plan");

        assertTrue(plan.containsKey(
                outDir.resolve("src/main/resources/db")
                        .resolve("schema-" + spec.table() + ".sql")
        ), "DDL SQL file missing in plan");

        assertTrue(plan.containsKey(
                outDir.resolve("src/main/resources/db")
                        .resolve("menu-" + spec.table() + ".sql")
        ), "Menu SQL file missing in plan");

        assertTrue(plan.containsKey(
                frontendOut.resolve("src/api").resolve(spec.module() + ".ts")
        ), "Vue API file missing in plan");

        assertTrue(plan.containsKey(
                frontendOut.resolve("src/views")
                        .resolve(spec.module())
                        .resolve("index.vue")
        ), "Vue page file missing in plan");
    }

    private static String pkgPath(String pkg) {
        return pkg.replace('.', '/');
    }
}
