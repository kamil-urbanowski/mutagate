package io.github.describeadmin.codegen;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

final class CodegenCliMutaGate34Test {

    @Test
    void unknownOptionTriggersUsageOutput() throws IOException {
        // capture output
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outContent, true, StandardCharsets.UTF_8);

        // run with an unknown parameter
        int exitCode = CodegenCli.run(new String[]{"spec.yaml", "--unknown"}, out);

        String output = outContent.toString(StandardCharsets.UTF_8);
        // the unknown argument message should be printed
        assertTrue(output.contains("✗ 未知参数: --unknown"),
                "Expected unknown parameter message. Output: " + output);
        // the usage message starts with 'describeadmin codegen'
        assertTrue(output.contains("describeadmin codegen"),
                "Expected usage message to be printed. Output: " + output);
        // the exit code should indicate error
        assertEquals(1, exitCode, "Expected exit code 1 for unknown argument");
    }
}
