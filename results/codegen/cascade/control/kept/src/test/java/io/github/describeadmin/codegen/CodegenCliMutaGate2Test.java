package io.github.describeadmin.codegen;

import io.github.describeadmin.codegen.generator.DdlGenerator;
import io.github.describeadmin.codegen.generator.JavaGenerator;
import io.github.describeadmin.codegen.generator.MenuSqlGenerator;
import io.github.describeadmin.codegen.generator.VueGenerator;
import io.github.describeadmin.codegen.model.Layout;
import io.github.describeadmin.codegen.model.ModuleSpec;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class CodegenCliMutaGate2Test {

    /** Utility matching the private pkgPath implementation in CodegenCli. */
    private static String pkgPath(String pkg) {
        return pkg.replace('.', '/');
    }

    @Test
    void plan_ShouldGenerateAllExpectedFilesWithCorrectPathsAndContents()
            throws Exception {

        // Arrange – create temporary directories for out & frontend outputs
        Path outDir = Files.createTempDirectory("outDir");
        Path frontendOut = Files.createTempDirectory("frontendOut");

        // Prepare a minimal ModuleSpec instance
        ModuleSpec spec = new ModuleSpec(
                "com.example",            // basePackage
                "blog",                   // module
                "Blog",                   // entity
                "blog",                   // table
                "Blog module comment",    // comment
                "/api/blog",              // apiPrefix
                Layout.NESTED,            // layout
                "spec.yaml",              // layoutOrigin
                List.of()                 // fields
        );

        // Act – invoke the method under test
        Map<Path, String> files = CodegenCli.plan(spec, outDir, frontendOut);

        // Build expected paths using the same logic as CodegenCli
        Path javaRoot = outDir.resolve("src/main/java");

        Path entityPath = javaRoot.resolve(pkgPath(spec.packageOf("entity")))
                .resolve(spec.entityClass() + ".java");
        Path mapperPath = javaRoot.resolve(pkgPath(spec.packageOf("mapper")))
                .resolve(spec.mapperClass() + ".java");
        Path servicePath = javaRoot.resolve(pkgPath(spec.packageOf("service")))
                .resolve(spec.serviceClass() + ".java");
        Path controllerPath = javaRoot.resolve(pkgPath(spec.packageOf("controller")))
                .resolve(spec.controllerClass() + ".java");
        Path ddlPath = outDir.resolve("src/main/resources/db")
                .resolve("schema-" + spec.table() + ".sql");
        Path menuPath = outDir.resolve("src/main/resources/db")
                .resolve("menu-" + spec.table() + ".sql");
        Path apiPath = frontendOut.resolve("src/api")
                .resolve(spec.module() + ".ts");
        Path pagePath = frontendOut.resolve("src/views")
                .resolve(spec.module())
                .resolve("index.vue");

        List<Path> expectedOrder = List.of(
                entityPath,
                mapperPath,
                servicePath,
                controllerPath,
                ddlPath,
                menuPath,
                apiPath,
                pagePath
        );

        // Assert collection size and order
        assertAll(
                () -> assertEquals(8, files.size(), "Map should contain 8 file entries"),
                () -> assertEquals(expectedOrder, new ArrayList<>(files.keySet()),
                        "Entries should be in the expected order")
        );

        // Assert each key is present and its value matches the generator output
        assertAll(
                () -> assertEquals(JavaGenerator.entity(spec), files.get(entityPath)),
                () -> assertEquals(JavaGenerator.mapper(spec), files.get(mapperPath)),
                () -> assertEquals(JavaGenerator.service(spec), files.get(servicePath)),
                () -> assertEquals(JavaGenerator.controller(spec), files.get(controllerPath)),
                () -> assertEquals(DdlGenerator.generate(spec), files.get(ddlPath)),
                () -> assertEquals(MenuSqlGenerator.generate(spec), files.get(menuPath)),
                () -> assertEquals(VueGenerator.api(spec), files.get(apiPath)),
                () -> assertEquals(VueGenerator.page(spec), files.get(pagePath))
        );
    }
}
