package io.github.describeadmin.codegen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CodegenCliMutaGate21Test {

    @Test
    void frontendOutputDefaultsToFrontendSubdirectoryOfOut(@TempDir Path tmp) throws Exception {
        Path spec = tmp.resolve("product.yaml");
        Files.writeString(spec, """
                basePackage: com.example.demo
                module: product
                entity: Product
                table: demo_product
                comment: 商品
                apiPrefix: /demo/product
                fields:
                  - name: name
                    type: string
                    comment: 名称
                    required: true
                """, StandardCharsets.UTF_8);

        Path outDir = tmp.resolve("out");
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buf, true, StandardCharsets.UTF_8);

        int code = CodegenCli.run(new String[] {spec.toString(), "--out", outDir.toString()}, out);

        assertEquals(0, code);
        assertTrue(Files.exists(outDir.resolve("frontend/src/api/product.ts")));
        assertTrue(Files.exists(outDir.resolve("frontend/src/views/product/index.vue")));
    }
}
