package io.github.describeadmin.codegen;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class CodegenCliMutaGate11Test {

    @Test
    void testPrintUsageOnHelp() throws Exception {
        // Arrange: capture output in a byte array
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(baos, true, StandardCharsets.UTF_8);

        // Act: invoke the CLI with a help flag
        int exit = CodegenCli.run(new String[] {"-h"}, out);

        // Convert captured output to string for assertions
        String output = baos.toString(StandardCharsets.UTF_8);

        // Assert that the exit code indicates success
        assertEquals(0, exit, "Help flag should result in exit code 0");

        // Assert that the usage information is present in the output
        assertTrue(output.contains("describeadmin codegen"),
                "Output should contain the usage header when help is requested");
        // Additional sanity checks may be added if desired
    }
}
