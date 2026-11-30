package io.github.describeadmin.codegen;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class CodegenCliMutaGate16Test {

    @Test
    void testRunUsageParameters() throws Exception {
        // Helper to run with given args and capture output & exit code
        var out = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(out, true, StandardCharsets.UTF_8);

        // 1. No arguments → usage printed, exit code 1
        int exit1 = CodegenCli.run(new String[0], ps);
        assertEquals(1, exit1, "Run with no args should exit with code 1");
        String text1 = out.toString(StandardCharsets.UTF_8);
        assertTrue(text1.contains("describeadmin codegen"),
                "Output should contain usage text");

        out.reset();

        // 2. "-h" argument → usage printed, exit code 0
        int exit2 = CodegenCli.run(new String[]{"-h"}, ps);
        assertEquals(0, exit2, "Run with '-h' should exit with code 0");
        String text2 = out.toString(StandardCharsets.UTF_8);
        assertTrue(text2.contains("describeadmin codegen"),
                "Output for '-h' should contain usage text");

        out.reset();

        // 3. "--help" argument → usage printed, exit code 0
        int exit3 = CodegenCli.run(new String[]{"--help"}, ps);
        assertEquals(0, exit3, "Run with '--help' should exit with code 0");
        String text3 = out.toString(StandardCharsets.UTF_8);
        assertTrue(text3.contains("describeadmin codegen"),
                "Output for '--help' should contain usage text");
    }
}
