package io.github.describeadmin.codegen;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

final class CodegenCliMutaGate1Test {

    @Test
    void testHelpOptionProducesUsageAndReturnsZero() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(baos, true, StandardCharsets.UTF_8);

        int status = CodegenCli.run(new String[] { "-h" }, out);

        assertEquals(0, status, "Help option should return exit code 0");
        String output = baos.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("describeadmin codegen —— 以 YAML 为输入生成薄业务代码"),
                "Usage output should contain the codegen banner");
        assertTrue(output.contains("用法:"), "Usage output should explain the usage section");
        assertTrue(output.contains("--out DIR"), "Usage should list the --out option");
    }
}
